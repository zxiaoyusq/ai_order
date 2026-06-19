package com.aiplatform.order;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.demand.DemandService;
import com.aiplatform.milestone.ProjectMilestone;
import com.aiplatform.milestone.mapper.ProjectMilestoneMapper;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.order.mapper.ProjectOrderMapper;
import com.aiplatform.payment.PaymentService;
import com.aiplatform.quote.Quote;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ProjectOrderService {

    private final ProjectOrderMapper mapper;
    private final UserService userService;
    private final DemandService demandService;
    private final PaymentService paymentService;
    private final ProjectMilestoneMapper milestoneMapper;
    private final OpsLogService opsLogService;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public ProjectOrder createFromAcceptedQuote(Quote q) {
        ProjectOrder o = new ProjectOrder();
        o.setOrderNo(genOrderNo());
        o.setDemandId(q.getDemandId());
        o.setQuoteId(q.getId());
        o.setClientUserId(q.getClientUserId());
        o.setDeveloperUserId(q.getDeveloperUserId());
        o.setAmount(q.getAmount());
        o.setStatus("WAIT_PAY");
        o.setCreatedAt(OffsetDateTime.now());
        o.setUpdatedAt(OffsetDateTime.now());
        mapper.insert(o);
        createDefaultMilestone(o);
        return o;
    }

    private void createDefaultMilestone(ProjectOrder o) {
        ProjectMilestone m = new ProjectMilestone();
        m.setOrderId(o.getId());
        m.setTitle("整体交付");
        m.setDescription("默认里程碑，可在支付前由需求方调整为多个阶段。");
        m.setAmount(o.getAmount());
        m.setSortOrder(1);
        m.setStatus("PENDING");
        m.setCreatedAt(OffsetDateTime.now());
        m.setUpdatedAt(OffsetDateTime.now());
        milestoneMapper.insert(m);
    }

    private String genOrderNo() {
        return "ORD" + OffsetDateTime.now().format(DTF) + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    public ProjectOrder getRequired(Long id) {
        ProjectOrder o = mapper.selectById(id);
        if (o == null) throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        return o;
    }

    public ProjectOrder getByQuoteId(Long quoteId) {
        return mapper.selectOne(new LambdaQueryWrapper<ProjectOrder>()
                .eq(ProjectOrder::getQuoteId, quoteId)
                .last("LIMIT 1"));
    }

    public Map<String, Object> mockPay(Long uid, Long id) {
        paymentService.mockPay(uid, id);
        return toVo(getRequired(id));
    }

    public Map<String, Object> submitDelivery(Long uid, Long id, String deliveryNote) {
        ProjectOrder o = getRequired(id);
        if (!o.getDeveloperUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"PAID_ESCROW".equals(o.getStatus()) && !"IN_PROGRESS".equals(o.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID);
        }
        o.setStatus("WAIT_ACCEPTANCE");
        o.setDeliveryNote(deliveryNote);
        o.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(o);
        opsLogService.audit(uid, "DEVELOPER", "SUBMIT_DELIVERY", "project_order", id);
        opsLogService.event(uid, "SUBMIT_DELIVERY", "project_order", id);
        return toVo(o);
    }

    public Map<String, Object> acceptDelivery(Long uid, Long id) {
        ProjectOrder o = getRequired(id);
        if (!o.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"WAIT_ACCEPTANCE".equals(o.getStatus())) throw new BizException(ErrorCode.ORDER_STATUS_INVALID);
        o.setStatus("COMPLETED");
        o.setCompletedAt(OffsetDateTime.now());
        o.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(o);
        demandService.updateStatus(o.getDemandId(), "COMPLETED");
        paymentService.settleOrder(o);
        opsLogService.audit(uid, "CLIENT", "ACCEPT_DELIVERY", "project_order", id);
        opsLogService.event(uid, "ACCEPT_DELIVERY", "project_order", id);
        return toVo(o);
    }

    public Map<String, Object> cancel(Long uid, Long id) {
        ProjectOrder o = getRequired(id);
        if (!o.getClientUserId().equals(uid) && !o.getDeveloperUserId().equals(uid)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        if (!"WAIT_PAY".equals(o.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "只有未支付的订单可以取消");
        }
        o.setStatus("CANCELLED");
        o.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(o);
        opsLogService.audit(uid, "ORDER_USER", "CANCEL_ORDER", "project_order", id);
        return toVo(o);
    }

    public PageResult<Map<String, Object>> listClient(Long uid, int page, int pageSize) {
        Page<ProjectOrder> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ProjectOrder> w = new LambdaQueryWrapper<>();
        w.eq(ProjectOrder::getClientUserId, uid).orderByDesc(ProjectOrder::getCreatedAt);
        return doListPage(p, w, page, pageSize);
    }

    public PageResult<Map<String, Object>> listDeveloper(Long uid, int page, int pageSize) {
        Page<ProjectOrder> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ProjectOrder> w = new LambdaQueryWrapper<>();
        w.eq(ProjectOrder::getDeveloperUserId, uid).orderByDesc(ProjectOrder::getCreatedAt);
        return doListPage(p, w, page, pageSize);
    }

    public PageResult<Map<String, Object>> listAdmin(int page, int pageSize) {
        Page<ProjectOrder> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ProjectOrder> w = new LambdaQueryWrapper<>();
        w.orderByDesc(ProjectOrder::getCreatedAt);
        return doListPage(p, w, page, pageSize);
    }

    private PageResult<Map<String, Object>> doListPage(Page<ProjectOrder> p, LambdaQueryWrapper<ProjectOrder> w, int page, int pageSize) {
        IPage<ProjectOrder> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (ProjectOrder o : res.getRecords()) list.add(toVo(o));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> detail(Long uid, String role, Long id) {
        ProjectOrder o = getRequired(id);
        if (!"ADMIN".equals(role)
                && !o.getClientUserId().equals(uid)
                && !o.getDeveloperUserId().equals(uid)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return toVo(o);
    }

    public Map<String, Object> toVo(ProjectOrder o) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", o.getId());
        m.put("orderNo", o.getOrderNo());
        m.put("demandId", o.getDemandId());
        m.put("quoteId", o.getQuoteId());
        m.put("clientUserId", o.getClientUserId());
        m.put("developerUserId", o.getDeveloperUserId());
        m.put("amount", o.getAmount());
        m.put("deliveryNote", o.getDeliveryNote());
        m.put("status", o.getStatus());
        m.put("paidAt", o.getPaidAt());
        m.put("completedAt", o.getCompletedAt());
        m.put("createdAt", o.getCreatedAt());
        m.put("updatedAt", o.getUpdatedAt());
        User c = userService.getOrNull(o.getClientUserId());
        if (c != null) {
            m.put("clientUsername", c.getUsername());
            m.put("clientNickname", c.getNickname());
        }
        User d = userService.getOrNull(o.getDeveloperUserId());
        if (d != null) {
            m.put("developerUsername", d.getUsername());
            m.put("developerNickname", d.getNickname());
        }
        try {
            m.put("demand", demandService.toVo(demandService.getRequired(o.getDemandId())));
        } catch (Exception ignored) {
        }
        LambdaQueryWrapper<ProjectMilestone> mw = new LambdaQueryWrapper<>();
        mw.eq(ProjectMilestone::getOrderId, o.getId()).orderByAsc(ProjectMilestone::getSortOrder);
        m.put("milestones", milestoneMapper.selectList(mw));
        return m;
    }
}
