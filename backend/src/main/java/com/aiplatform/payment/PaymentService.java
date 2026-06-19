package com.aiplatform.payment;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.demand.DemandService;
import com.aiplatform.message.MessageService;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.order.ProjectOrder;
import com.aiplatform.order.mapper.ProjectOrderMapper;
import com.aiplatform.payment.mapper.PaymentOrderMapper;
import com.aiplatform.payment.mapper.PaymentTransactionMapper;
import com.aiplatform.payment.mapper.PlatformCommissionMapper;
import com.aiplatform.payment.mapper.WalletAccountMapper;
import com.aiplatform.payment.mapper.WithdrawRequestMapper;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.1000");
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final PaymentOrderMapper paymentOrderMapper;
    private final PaymentTransactionMapper transactionMapper;
    private final PlatformCommissionMapper commissionMapper;
    private final WalletAccountMapper walletMapper;
    private final WithdrawRequestMapper withdrawRequestMapper;
    private final ProjectOrderMapper orderMapper;
    private final DemandService demandService;
    private final UserService userService;
    private final OpsLogService opsLogService;
    private final MessageService messageService;

    @Transactional
    public Map<String, Object> createPaymentOrder(Long uid, CreatePaymentOrderRequest req) {
        ProjectOrder order = orderMapper.selectById(req.getOrderId());
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        if (!order.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"WAIT_PAY".equals(order.getStatus()) && !"PAID_ESCROW".equals(order.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "当前订单状态不能创建支付单");
        }
        if (req.getIdempotencyKey() != null && !req.getIdempotencyKey().isBlank()) {
            PaymentOrder exist = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                    .eq(PaymentOrder::getIdempotencyKey, req.getIdempotencyKey()));
            if (exist != null) return toVo(exist);
        }
        PaymentOrder existingForOrder = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getOrderId, order.getId())
                .in(PaymentOrder::getStatus, List.of("CREATED", "PAYING", "PAID"))
                .last("LIMIT 1"));
        if (existingForOrder != null) return toVo(existingForOrder);

        PaymentOrder po = new PaymentOrder();
        po.setPaymentNo(genNo("PAY"));
        po.setOrderId(order.getId());
        po.setClientUserId(uid);
        po.setAmount(order.getAmount());
        po.setChannel(req.getChannel() == null ? "MOCK" : req.getChannel());
        po.setStatus("CREATED");
        po.setIdempotencyKey(req.getIdempotencyKey());
        po.setCreatedAt(OffsetDateTime.now());
        po.setUpdatedAt(OffsetDateTime.now());
        paymentOrderMapper.insert(po);
        opsLogService.audit(uid, "CLIENT", "CREATE_PAYMENT_ORDER", "payment_order", po.getId());
        return toVo(po);
    }

    @Transactional
    public Map<String, Object> mockPay(Long uid, Long orderId) {
        PaymentOrder po = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getOrderId, orderId)
                .last("LIMIT 1"));
        if (po == null) {
            CreatePaymentOrderRequest req = new CreatePaymentOrderRequest();
            req.setOrderId(orderId);
            req.setChannel("MOCK");
            createPaymentOrder(uid, req);
            po = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                    .eq(PaymentOrder::getOrderId, orderId)
                    .last("LIMIT 1"));
        }
        return completePayment(uid, po.getId(), true);
    }

    @Transactional
    public Map<String, Object> callback(PaymentCallbackRequest req) {
        PaymentOrder po = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getPaymentNo, req.getPaymentNo()));
        if (po == null) throw new BizException(ErrorCode.NOT_FOUND, "支付单不存在");
        return completePayment(po.getClientUserId(), po.getId(), false);
    }

    @Transactional
    public Map<String, Object> completePayment(Long uid, Long paymentOrderId, boolean requireOwner) {
        PaymentOrder po = paymentOrderMapper.selectById(paymentOrderId);
        if (po == null) throw new BizException(ErrorCode.NOT_FOUND, "支付单不存在");
        if (requireOwner && !po.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        ProjectOrder order = orderMapper.selectById(po.getOrderId());
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        if ("PAID".equals(po.getStatus())) return toVo(po);
        if (!"WAIT_PAY".equals(order.getStatus())) {
            if ("PAID_ESCROW".equals(order.getStatus()) || "IN_PROGRESS".equals(order.getStatus())
                    || "WAIT_ACCEPTANCE".equals(order.getStatus()) || "COMPLETED".equals(order.getStatus())) {
                po.setStatus("PAID");
                paymentOrderMapper.updateById(po);
                return toVo(po);
            }
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID);
        }

        OffsetDateTime now = OffsetDateTime.now();
        po.setStatus("PAID");
        po.setPaidAt(now);
        po.setUpdatedAt(now);
        paymentOrderMapper.updateById(po);

        PaymentTransaction tx = new PaymentTransaction();
        tx.setPaymentOrderId(po.getId());
        tx.setOrderId(order.getId());
        tx.setTransactionNo(genNo("TX"));
        tx.setChannel(po.getChannel());
        tx.setAmount(po.getAmount());
        tx.setStatus("SUCCESS");
        tx.setCreatedAt(now);
        transactionMapper.insert(tx);

        order.setStatus("PAID_ESCROW");
        order.setPaidAt(now);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        demandService.updateStatus(order.getDemandId(), "IN_PROGRESS");

        ensureWallet(order.getDeveloperUserId());
        BigDecimal commissionAmount = order.getAmount().multiply(COMMISSION_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal settlement = order.getAmount().subtract(commissionAmount).setScale(2, RoundingMode.HALF_UP);
        PlatformCommission commission = new PlatformCommission();
        commission.setOrderId(order.getId());
        commission.setPaymentOrderId(po.getId());
        commission.setDeveloperUserId(order.getDeveloperUserId());
        commission.setOrderAmount(order.getAmount());
        commission.setCommissionRate(COMMISSION_RATE);
        commission.setCommissionAmount(commissionAmount);
        commission.setDeveloperSettlementAmount(settlement);
        commission.setStatus("PENDING");
        commission.setCreatedAt(now);
        commissionMapper.insert(commission);

        WalletAccount wallet = ensureWallet(order.getDeveloperUserId());
        wallet.setPendingSettlement(nullToZero(wallet.getPendingSettlement()).add(settlement));
        wallet.setUpdatedAt(now);
        walletMapper.updateById(wallet);

        opsLogService.audit(uid, "CLIENT", "PAY_ORDER", "project_order", order.getId());
        opsLogService.event(uid, "PAY_ORDER", "project_order", order.getId());
        messageService.sendSystemMessage(order.getClientUserId(), order.getDeveloperUserId(), order.getDemandId(), null,
                order.getDeveloperUserId(), "订单已支付并进入平台担保，项目可以开始交付", "ORDER_CARD", order.getId());
        return toVo(po);
    }

    @Transactional
    public void settleOrder(ProjectOrder order) {
        PlatformCommission commission = commissionMapper.selectOne(new LambdaQueryWrapper<PlatformCommission>()
                .eq(PlatformCommission::getOrderId, order.getId())
                .eq(PlatformCommission::getStatus, "PENDING")
                .last("LIMIT 1"));
        if (commission == null) return;
        WalletAccount wallet = ensureWallet(order.getDeveloperUserId());
        BigDecimal settlement = nullToZero(commission.getDeveloperSettlementAmount());
        wallet.setPendingSettlement(nullToZero(wallet.getPendingSettlement()).subtract(settlement).max(BigDecimal.ZERO));
        wallet.setBalance(nullToZero(wallet.getBalance()).add(settlement));
        wallet.setTotalIncome(nullToZero(wallet.getTotalIncome()).add(settlement));
        wallet.setUpdatedAt(OffsetDateTime.now());
        walletMapper.updateById(wallet);
        commission.setStatus("SETTLED");
        commission.setSettledAt(OffsetDateTime.now());
        commissionMapper.updateById(commission);
    }

    public PaymentOrder getRequired(Long id) {
        PaymentOrder po = paymentOrderMapper.selectById(id);
        if (po == null) throw new BizException(ErrorCode.NOT_FOUND, "支付单不存在");
        return po;
    }

    public Map<String, Object> detail(Long uid, String role, Long id) {
        PaymentOrder po = getRequired(id);
        if (!"ADMIN".equals(role) && !po.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        return toVo(po);
    }

    public PageResult<Map<String, Object>> listPaymentOrders(int page, int pageSize) {
        Page<PaymentOrder> p = new Page<>(page, pageSize);
        IPage<PaymentOrder> res = paymentOrderMapper.selectPage(p, new LambdaQueryWrapper<PaymentOrder>().orderByDesc(PaymentOrder::getCreatedAt));
        List<Map<String, Object>> list = new ArrayList<>();
        for (PaymentOrder po : res.getRecords()) list.add(toVo(po));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<Map<String, Object>> listTransactions(int page, int pageSize) {
        Page<PaymentTransaction> p = new Page<>(page, pageSize);
        IPage<PaymentTransaction> res = transactionMapper.selectPage(p, new LambdaQueryWrapper<PaymentTransaction>().orderByDesc(PaymentTransaction::getCreatedAt));
        List<Map<String, Object>> list = new ArrayList<>();
        for (PaymentTransaction tx : res.getRecords()) list.add(transactionVo(tx));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<Map<String, Object>> listCommissions(int page, int pageSize) {
        Page<PlatformCommission> p = new Page<>(page, pageSize);
        IPage<PlatformCommission> res = commissionMapper.selectPage(p, new LambdaQueryWrapper<PlatformCommission>().orderByDesc(PlatformCommission::getCreatedAt));
        List<Map<String, Object>> list = new ArrayList<>();
        for (PlatformCommission c : res.getRecords()) list.add(commissionVo(c));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<WithdrawRequest> listWithdraws(int page, int pageSize) {
        Page<WithdrawRequest> p = new Page<>(page, pageSize);
        IPage<WithdrawRequest> res = withdrawRequestMapper.selectPage(p, new LambdaQueryWrapper<WithdrawRequest>().orderByDesc(WithdrawRequest::getCreatedAt));
        return PageResult.of(res.getRecords(), res.getTotal(), page, pageSize);
    }

    public WalletAccount ensureWallet(Long userId) {
        WalletAccount wallet = walletMapper.selectOne(new LambdaQueryWrapper<WalletAccount>().eq(WalletAccount::getUserId, userId));
        if (wallet != null) return wallet;
        wallet = new WalletAccount();
        wallet.setUserId(userId);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozenBalance(BigDecimal.ZERO);
        wallet.setPendingSettlement(BigDecimal.ZERO);
        wallet.setTotalIncome(BigDecimal.ZERO);
        wallet.setCreatedAt(OffsetDateTime.now());
        wallet.setUpdatedAt(OffsetDateTime.now());
        walletMapper.insert(wallet);
        return wallet;
    }

    public Map<String, Object> toVo(PaymentOrder po) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", po.getId());
        m.put("paymentNo", po.getPaymentNo());
        m.put("orderId", po.getOrderId());
        m.put("clientUserId", po.getClientUserId());
        m.put("amount", po.getAmount());
        m.put("channel", po.getChannel());
        m.put("status", po.getStatus());
        m.put("paidAt", po.getPaidAt());
        m.put("createdAt", po.getCreatedAt());
        User u = userService.getOrNull(po.getClientUserId());
        if (u != null) {
            m.put("clientUsername", u.getUsername());
            m.put("clientNickname", u.getNickname());
        }
        return m;
    }

    private Map<String, Object> transactionVo(PaymentTransaction tx) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", tx.getId());
        m.put("paymentOrderId", tx.getPaymentOrderId());
        m.put("orderId", tx.getOrderId());
        m.put("transactionNo", tx.getTransactionNo());
        m.put("channel", tx.getChannel());
        m.put("amount", tx.getAmount());
        m.put("status", tx.getStatus());
        m.put("createdAt", tx.getCreatedAt());
        return m;
    }

    private Map<String, Object> commissionVo(PlatformCommission c) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", c.getId());
        m.put("orderId", c.getOrderId());
        m.put("paymentOrderId", c.getPaymentOrderId());
        m.put("developerUserId", c.getDeveloperUserId());
        m.put("orderAmount", c.getOrderAmount());
        m.put("commissionRate", c.getCommissionRate());
        m.put("commissionAmount", c.getCommissionAmount());
        m.put("developerSettlementAmount", c.getDeveloperSettlementAmount());
        m.put("status", c.getStatus());
        m.put("createdAt", c.getCreatedAt());
        m.put("settledAt", c.getSettledAt());
        User u = userService.getOrNull(c.getDeveloperUserId());
        if (u != null) {
            m.put("developerUsername", u.getUsername());
            m.put("developerNickname", u.getNickname());
        }
        return m;
    }

    private String genNo(String prefix) {
        return prefix + OffsetDateTime.now().format(DTF) + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    private BigDecimal nullToZero(BigDecimal n) {
        return n == null ? BigDecimal.ZERO : n;
    }

    @Data
    public static class CreatePaymentOrderRequest {
        private Long orderId;
        private String channel;
        private String idempotencyKey;
    }

    @Data
    public static class PaymentCallbackRequest {
        private String paymentNo;
        private String externalTransactionNo;
        private String status;
    }
}
