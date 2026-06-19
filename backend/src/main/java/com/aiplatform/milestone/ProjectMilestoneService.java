package com.aiplatform.milestone;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.demand.DemandService;
import com.aiplatform.message.MessageService;
import com.aiplatform.milestone.mapper.ProjectMilestoneMapper;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.order.ProjectOrder;
import com.aiplatform.order.mapper.ProjectOrderMapper;
import com.aiplatform.payment.PaymentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectMilestoneService {

    private final ProjectMilestoneMapper milestoneMapper;
    private final ProjectOrderMapper orderMapper;
    private final DemandService demandService;
    private final PaymentService paymentService;
    private final OpsLogService opsLogService;
    private final MessageService messageService;

    public List<ProjectMilestone> list(Long uid, String role, Long orderId) {
        ProjectOrder order = mustGetOrder(uid, role, orderId);
        return listByOrder(order.getId());
    }

    @Transactional
    public List<ProjectMilestone> replace(Long uid, Long orderId, List<MilestoneRequest> reqs) {
        ProjectOrder order = mustGetOrder(uid, "CLIENT", orderId);
        if (!order.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"WAIT_PAY".equals(order.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "只能在支付前配置里程碑");
        }
        if (reqs == null || reqs.isEmpty()) throw new BizException(ErrorCode.BAD_REQUEST, "至少需要一个里程碑");
        BigDecimal sum = BigDecimal.ZERO;
        for (MilestoneRequest r : reqs) {
            if (r.getAmount() == null || r.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(ErrorCode.BAD_REQUEST, "里程碑金额必须大于 0");
            }
            sum = sum.add(r.getAmount());
        }
        if (sum.compareTo(order.getAmount()) != 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "里程碑金额合计必须等于订单金额");
        }
        milestoneMapper.delete(new LambdaQueryWrapper<ProjectMilestone>().eq(ProjectMilestone::getOrderId, orderId));
        int i = 1;
        for (MilestoneRequest r : reqs) {
            ProjectMilestone m = new ProjectMilestone();
            m.setOrderId(orderId);
            m.setTitle(r.getTitle());
            m.setDescription(r.getDescription());
            m.setAmount(r.getAmount());
            m.setSortOrder(r.getSortOrder() == null ? i : r.getSortOrder());
            m.setStatus("PENDING");
            m.setCreatedAt(OffsetDateTime.now());
            m.setUpdatedAt(OffsetDateTime.now());
            milestoneMapper.insert(m);
            i++;
        }
        opsLogService.audit(uid, "CLIENT", "CONFIGURE_MILESTONES", "project_order", orderId);
        return listByOrder(orderId);
    }

    @Transactional
    public ProjectMilestone submit(Long uid, Long milestoneId, DeliveryRequest req) {
        ProjectMilestone m = mustGetMilestone(milestoneId);
        ProjectOrder order = mustGetOrder(uid, "DEVELOPER", m.getOrderId());
        if (!order.getDeveloperUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"PAID_ESCROW".equals(order.getStatus()) && !"IN_PROGRESS".equals(order.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "订单未支付或不能交付");
        }
        if (!"PENDING".equals(m.getStatus()) && !"REJECTED".equals(m.getStatus()) && !"IN_PROGRESS".equals(m.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "当前里程碑不能提交");
        }
        OffsetDateTime now = OffsetDateTime.now();
        m.setStatus("WAIT_ACCEPTANCE");
        m.setDeliveryNote(req == null ? null : req.getDeliveryNote());
        m.setSubmittedAt(now);
        m.setUpdatedAt(now);
        milestoneMapper.updateById(m);
        if (!"IN_PROGRESS".equals(order.getStatus())) {
            order.setStatus("IN_PROGRESS");
            order.setUpdatedAt(now);
            orderMapper.updateById(order);
        }
        opsLogService.audit(uid, "DEVELOPER", "SUBMIT_MILESTONE", "project_milestone", milestoneId);
        opsLogService.event(uid, "SUBMIT_MILESTONE", "project_milestone", milestoneId);
        messageService.sendSystemMessage(order.getClientUserId(), order.getDeveloperUserId(), order.getDemandId(), null,
                order.getClientUserId(), "工程师提交了里程碑交付，请验收", "MILESTONE_CARD", milestoneId);
        return m;
    }

    @Transactional
    public ProjectMilestone accept(Long uid, Long milestoneId) {
        ProjectMilestone m = mustGetMilestone(milestoneId);
        ProjectOrder order = mustGetOrder(uid, "CLIENT", m.getOrderId());
        if (!order.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"WAIT_ACCEPTANCE".equals(m.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "里程碑不是待验收状态");
        }
        OffsetDateTime now = OffsetDateTime.now();
        m.setStatus("ACCEPTED");
        m.setAcceptedAt(now);
        m.setUpdatedAt(now);
        milestoneMapper.updateById(m);
        completeOrderIfAllAccepted(order, now);
        opsLogService.audit(uid, "CLIENT", "ACCEPT_MILESTONE", "project_milestone", milestoneId);
        opsLogService.event(uid, "ACCEPT_MILESTONE", "project_milestone", milestoneId);
        messageService.sendSystemMessage(order.getClientUserId(), order.getDeveloperUserId(), order.getDemandId(), null,
                order.getDeveloperUserId(), "里程碑已验收通过", "MILESTONE_CARD", milestoneId);
        return m;
    }

    @Transactional
    public ProjectMilestone reject(Long uid, Long milestoneId, RejectRequest req) {
        ProjectMilestone m = mustGetMilestone(milestoneId);
        ProjectOrder order = mustGetOrder(uid, "CLIENT", m.getOrderId());
        if (!order.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
        if (!"WAIT_ACCEPTANCE".equals(m.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "里程碑不是待验收状态");
        }
        m.setStatus("REJECTED");
        m.setRejectReason(req == null ? null : req.getRejectReason());
        m.setRejectedAt(OffsetDateTime.now());
        m.setUpdatedAt(OffsetDateTime.now());
        milestoneMapper.updateById(m);
        opsLogService.audit(uid, "CLIENT", "REJECT_MILESTONE", "project_milestone", milestoneId);
        messageService.sendSystemMessage(order.getClientUserId(), order.getDeveloperUserId(), order.getDemandId(), null,
                order.getDeveloperUserId(), "里程碑验收被驳回，请根据意见重新提交", "MILESTONE_CARD", milestoneId);
        return m;
    }

    private void completeOrderIfAllAccepted(ProjectOrder order, OffsetDateTime now) {
        Long remaining = milestoneMapper.selectCount(new LambdaQueryWrapper<ProjectMilestone>()
                .eq(ProjectMilestone::getOrderId, order.getId())
                .ne(ProjectMilestone::getStatus, "ACCEPTED"));
        if (remaining != null && remaining > 0) return;
        order.setStatus("COMPLETED");
        order.setCompletedAt(now);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        demandService.updateStatus(order.getDemandId(), "COMPLETED");
        paymentService.settleOrder(order);
    }

    private ProjectOrder mustGetOrder(Long uid, String role, Long orderId) {
        ProjectOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        if (!"ADMIN".equals(role) && !uid.equals(order.getClientUserId()) && !uid.equals(order.getDeveloperUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return order;
    }

    private ProjectMilestone mustGetMilestone(Long milestoneId) {
        ProjectMilestone m = milestoneMapper.selectById(milestoneId);
        if (m == null) throw new BizException(ErrorCode.NOT_FOUND, "里程碑不存在");
        return m;
    }

    private List<ProjectMilestone> listByOrder(Long orderId) {
        return milestoneMapper.selectList(new LambdaQueryWrapper<ProjectMilestone>()
                .eq(ProjectMilestone::getOrderId, orderId)
                .orderByAsc(ProjectMilestone::getSortOrder));
    }

    @Data
    public static class MilestoneRequest {
        private String title;
        private String description;
        private BigDecimal amount;
        private Integer sortOrder;
    }

    @Data
    public static class DeliveryRequest {
        private String deliveryNote;
    }

    @Data
    public static class RejectRequest {
        private String rejectReason;
    }
}
