package com.aiplatform.quote;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.demand.Demand;
import com.aiplatform.demand.DemandService;
import com.aiplatform.message.MessageService;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.order.ProjectOrder;
import com.aiplatform.order.ProjectOrderService;
import com.aiplatform.quote.mapper.QuoteMapper;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private final QuoteMapper mapper;
    private final DemandService demandService;
    private final ProjectOrderService projectOrderService;
    private final UserService userService;
    private final OpsLogService opsLogService;
    private final MessageService messageService;

    public Quote submit(Long developerUid, Quote in) {
        Demand d = demandService.getRequired(in.getDemandId());
        if (!"APPROVED".equals(d.getAuditStatus())) {
            throw new BizException(ErrorCode.DEMAND_NOT_AUDIT);
        }
        if (!"PUBLISHED".equals(d.getStatus()) && !"COMMUNICATING".equals(d.getStatus())) {
            throw new BizException(ErrorCode.DEMAND_ALREADY_SELECTED, "需求当前状态不接受报价");
        }
        Quote q = new Quote();
        q.setDemandId(d.getId());
        q.setDeveloperUserId(developerUid);
        q.setClientUserId(d.getClientUserId());
        q.setAmount(in.getAmount());
        q.setDeliveryDays(in.getDeliveryDays());
        q.setSolution(in.getSolution());
        q.setDeliverables(in.getDeliverables());
        q.setMilestones(in.getMilestones());
        q.setStatus("PENDING");
        q.setCreatedAt(OffsetDateTime.now());
        q.setUpdatedAt(OffsetDateTime.now());
        mapper.insert(q);
        opsLogService.audit(developerUid, "DEVELOPER", "SUBMIT_QUOTE", "quote", q.getId());
        opsLogService.event(developerUid, "SUBMIT_QUOTE", "quote", q.getId());
        messageService.sendSystemMessage(q.getClientUserId(), q.getDeveloperUserId(), q.getDemandId(), null,
                q.getClientUserId(), "收到新的项目报价", "QUOTE_CARD", q.getId());
        if ("PUBLISHED".equals(d.getStatus())) {
            demandService.updateStatus(d.getId(), "COMMUNICATING");
        }
        return q;
    }

    public Quote getRequired(Long id) {
        Quote q = mapper.selectById(id);
        if (q == null) throw new BizException(ErrorCode.NOT_FOUND, "报价不存在");
        return q;
    }

    @Transactional
    public Map<String, Object> accept(Long clientUid, Long quoteId) {
        Quote q = getRequired(quoteId);
        if (!q.getClientUserId().equals(clientUid)) throw new BizException(ErrorCode.FORBIDDEN);
        if ("ACCEPTED".equals(q.getStatus())) {
            ProjectOrder exist = projectOrderService.getByQuoteId(q.getId());
            Map<String, Object> data = toVo(q);
            if (exist != null) data.put("order", projectOrderService.toVo(exist));
            return data;
        }
        if (!"PENDING".equals(q.getStatus()) && !"VIEWED".equals(q.getStatus())) {
            throw new BizException(ErrorCode.QUOTE_NOT_PENDING);
        }
        q.setStatus("ACCEPTED");
        q.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(q);
        // 把同一需求其它 PENDING/VIEWED 报价改 REJECTED
        LambdaQueryWrapper<Quote> w = new LambdaQueryWrapper<>();
        w.eq(Quote::getDemandId, q.getDemandId())
                .ne(Quote::getId, q.getId())
                .in(Quote::getStatus, List.of("PENDING", "VIEWED"));
        List<Quote> rest = mapper.selectList(w);
        for (Quote r : rest) {
            r.setStatus("REJECTED");
            r.setUpdatedAt(OffsetDateTime.now());
            mapper.updateById(r);
        }
        demandService.updateStatus(q.getDemandId(), "SELECTED");
        ProjectOrder order = projectOrderService.createFromAcceptedQuote(q);
        opsLogService.audit(clientUid, "CLIENT", "ACCEPT_QUOTE", "quote", q.getId());
        opsLogService.event(clientUid, "ACCEPT_QUOTE", "quote", q.getId());
        messageService.sendSystemMessage(q.getClientUserId(), q.getDeveloperUserId(), q.getDemandId(), null,
                q.getDeveloperUserId(), "报价已被接受，请等待需求方支付", "ORDER_CARD", order.getId());
        Map<String, Object> data = toVo(q);
        data.put("order", projectOrderService.toVo(order));
        return data;
    }

    public Map<String, Object> reject(Long clientUid, Long quoteId) {
        Quote q = getRequired(quoteId);
        if (!q.getClientUserId().equals(clientUid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"PENDING".equals(q.getStatus()) && !"VIEWED".equals(q.getStatus())) {
            throw new BizException(ErrorCode.QUOTE_NOT_PENDING);
        }
        q.setStatus("REJECTED");
        q.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(q);
        return toVo(q);
    }

    public Map<String, Object> withdraw(Long developerUid, Long quoteId) {
        Quote q = getRequired(quoteId);
        if (!q.getDeveloperUserId().equals(developerUid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"PENDING".equals(q.getStatus()) && !"VIEWED".equals(q.getStatus())) {
            throw new BizException(ErrorCode.QUOTE_NOT_PENDING);
        }
        q.setStatus("WITHDRAWN");
        q.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(q);
        return toVo(q);
    }

    public PageResult<Map<String, Object>> listForDeveloper(Long uid, int page, int pageSize) {
        Page<Quote> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Quote> w = new LambdaQueryWrapper<>();
        w.eq(Quote::getDeveloperUserId, uid).orderByDesc(Quote::getCreatedAt);
        IPage<Quote> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Quote q : res.getRecords()) list.add(toVo(q));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<Map<String, Object>> listForClient(Long uid, Long demandId, int page, int pageSize) {
        Page<Quote> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Quote> w = new LambdaQueryWrapper<>();
        w.eq(Quote::getClientUserId, uid);
        if (demandId != null) w.eq(Quote::getDemandId, demandId);
        w.orderByDesc(Quote::getCreatedAt);
        IPage<Quote> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Quote q : res.getRecords()) list.add(toVo(q));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> toVo(Quote q) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", q.getId());
        m.put("demandId", q.getDemandId());
        m.put("developerUserId", q.getDeveloperUserId());
        m.put("clientUserId", q.getClientUserId());
        m.put("amount", q.getAmount());
        m.put("deliveryDays", q.getDeliveryDays());
        m.put("solution", q.getSolution());
        m.put("deliverables", q.getDeliverables());
        m.put("milestones", q.getMilestones());
        m.put("status", q.getStatus());
        m.put("createdAt", q.getCreatedAt());
        m.put("updatedAt", q.getUpdatedAt());
        User d = userService.getOrNull(q.getDeveloperUserId());
        if (d != null) {
            m.put("developerUsername", d.getUsername());
            m.put("developerNickname", d.getNickname());
            m.put("developerAvatarUrl", d.getAvatarUrl());
        }
        User c = userService.getOrNull(q.getClientUserId());
        if (c != null) {
            m.put("clientUsername", c.getUsername());
            m.put("clientNickname", c.getNickname());
        }
        try {
            Demand demand = demandService.getRequired(q.getDemandId());
            Map<String, Object> dm = new HashMap<>();
            dm.put("id", demand.getId());
            dm.put("title", demand.getTitle());
            dm.put("category", demand.getCategory());
            dm.put("status", demand.getStatus());
            m.put("demand", dm);
        } catch (Exception ignored) {
        }
        return m;
    }
}
