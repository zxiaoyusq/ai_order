package com.aiplatform.review;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.order.ProjectOrder;
import com.aiplatform.order.mapper.ProjectOrderMapper;
import com.aiplatform.review.mapper.ClientStatsMapper;
import com.aiplatform.review.mapper.DeveloperStatsMapper;
import com.aiplatform.review.mapper.ReviewMapper;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final DeveloperStatsMapper developerStatsMapper;
    private final ClientStatsMapper clientStatsMapper;
    private final ProjectOrderMapper orderMapper;
    private final UserService userService;
    private final OpsLogService opsLogService;

    @Transactional
    public Map<String, Object> create(Long uid, String role, Long orderId, ReviewRequest req) {
        ProjectOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID, "订单完成后才能评价");
        }
        boolean client = uid.equals(order.getClientUserId()) && "CLIENT".equals(role);
        boolean developer = uid.equals(order.getDeveloperUserId()) && "DEVELOPER".equals(role);
        if (!client && !developer) throw new BizException(ErrorCode.FORBIDDEN);
        Long exist = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .eq(Review::getReviewerUserId, uid));
        if (exist != null && exist > 0) throw new BizException(ErrorCode.CONFLICT, "该订单已评价");
        if (req == null || req.getRating() == null || req.getRating() < 1 || req.getRating() > 5) {
            throw new BizException(ErrorCode.BAD_REQUEST, "评分必须为 1-5");
        }
        Review review = new Review();
        review.setOrderId(orderId);
        review.setReviewerUserId(uid);
        review.setRevieweeUserId(client ? order.getDeveloperUserId() : order.getClientUserId());
        review.setReviewerRole(role);
        review.setRating(req.getRating());
        review.setContent(req.getContent());
        review.setVisible(true);
        review.setCreatedAt(OffsetDateTime.now());
        review.setUpdatedAt(OffsetDateTime.now());
        reviewMapper.insert(review);
        refreshStats(order.getDeveloperUserId(), order.getClientUserId());
        opsLogService.audit(uid, role, "CREATE_REVIEW", "review", review.getId());
        opsLogService.event(uid, "CREATE_REVIEW", "review", review.getId());
        return toVo(review);
    }

    public List<Map<String, Object>> listOrderReviews(Long uid, String role, Long orderId) {
        ProjectOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        if (!"ADMIN".equals(role) && !uid.equals(order.getClientUserId()) && !uid.equals(order.getDeveloperUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .orderByDesc(Review::getCreatedAt));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Review r : reviews) list.add(toVo(r));
        return list;
    }

    public PageResult<Map<String, Object>> listAdmin(Boolean visible, int page, int pageSize) {
        Page<Review> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Review> w = new LambdaQueryWrapper<>();
        if (visible != null) w.eq(Review::getVisible, visible);
        w.orderByDesc(Review::getCreatedAt);
        IPage<Review> res = reviewMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Review r : res.getRecords()) list.add(toVo(r));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    @Transactional
    public void setVisible(Long id, boolean visible) {
        Review review = reviewMapper.selectById(id);
        if (review == null) throw new BizException(ErrorCode.NOT_FOUND, "评价不存在");
        review.setVisible(visible);
        review.setUpdatedAt(OffsetDateTime.now());
        reviewMapper.updateById(review);
        ProjectOrder order = orderMapper.selectById(review.getOrderId());
        if (order != null) refreshStats(order.getDeveloperUserId(), order.getClientUserId());
    }

    public DeveloperStats getDeveloperStats(Long developerUserId) {
        DeveloperStats stats = developerStatsMapper.selectById(developerUserId);
        if (stats == null) {
            refreshDeveloperStats(developerUserId);
            stats = developerStatsMapper.selectById(developerUserId);
        }
        return stats;
    }

    public ClientStats getClientStats(Long clientUserId) {
        ClientStats stats = clientStatsMapper.selectById(clientUserId);
        if (stats == null) {
            refreshClientStats(clientUserId);
            stats = clientStatsMapper.selectById(clientUserId);
        }
        return stats;
    }

    public void refreshStats(Long developerUserId, Long clientUserId) {
        refreshDeveloperStats(developerUserId);
        refreshClientStats(clientUserId);
    }

    private void refreshDeveloperStats(Long developerUserId) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getRevieweeUserId, developerUserId)
                .eq(Review::getVisible, true));
        long reviewCount = reviews.size();
        long positive = reviews.stream().filter(r -> r.getRating() != null && r.getRating() >= 4).count();
        BigDecimal rating = reviewCount == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(
                reviews.stream().mapToInt(r -> r.getRating() == null ? 0 : r.getRating()).average().orElse(0)
        ).setScale(2, RoundingMode.HALF_UP);
        long deals = orderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getDeveloperUserId, developerUserId));
        long completed = orderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getDeveloperUserId, developerUserId).eq(ProjectOrder::getStatus, "COMPLETED"));
        long cancelled = orderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getDeveloperUserId, developerUserId).eq(ProjectOrder::getStatus, "CANCELLED"));
        DeveloperStats stats = developerStatsMapper.selectById(developerUserId);
        if (stats == null) {
            stats = new DeveloperStats();
            stats.setDeveloperUserId(developerUserId);
        }
        stats.setRating(rating);
        stats.setReviewCount((int) reviewCount);
        stats.setDealCount((int) deals);
        stats.setCompletedOrderCount((int) completed);
        stats.setCancelledOrderCount((int) cancelled);
        stats.setCompletionRate(deals == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(completed).divide(BigDecimal.valueOf(deals), 4, RoundingMode.HALF_UP));
        stats.setPositiveRate(reviewCount == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(positive).divide(BigDecimal.valueOf(reviewCount), 4, RoundingMode.HALF_UP));
        stats.setUpdatedAt(OffsetDateTime.now());
        if (developerStatsMapper.selectById(developerUserId) == null) developerStatsMapper.insert(stats);
        else developerStatsMapper.updateById(stats);
    }

    private void refreshClientStats(Long clientUserId) {
        long demandCount = 0;
        long completed = orderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getClientUserId, clientUserId).eq(ProjectOrder::getStatus, "COMPLETED"));
        long cancelled = orderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getClientUserId, clientUserId).eq(ProjectOrder::getStatus, "CANCELLED"));
        long orders = orderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getClientUserId, clientUserId));
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getRevieweeUserId, clientUserId)
                .eq(Review::getVisible, true));
        BigDecimal rating = reviews.isEmpty() ? BigDecimal.ZERO : BigDecimal.valueOf(
                reviews.stream().mapToInt(r -> r.getRating() == null ? 0 : r.getRating()).average().orElse(0)
        ).setScale(2, RoundingMode.HALF_UP);
        ClientStats stats = clientStatsMapper.selectById(clientUserId);
        if (stats == null) {
            stats = new ClientStats();
            stats.setClientUserId(clientUserId);
        } else if (stats.getDemandCount() != null) {
            demandCount = stats.getDemandCount();
        }
        stats.setDemandCount((int) demandCount);
        stats.setCompletedOrderCount((int) completed);
        stats.setCancelledOrderCount((int) cancelled);
        stats.setCancelRate(orders == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(cancelled).divide(BigDecimal.valueOf(orders), 4, RoundingMode.HALF_UP));
        stats.setReviewCount(reviews.size());
        stats.setRating(rating);
        stats.setUpdatedAt(OffsetDateTime.now());
        if (clientStatsMapper.selectById(clientUserId) == null) clientStatsMapper.insert(stats);
        else clientStatsMapper.updateById(stats);
    }

    private Map<String, Object> toVo(Review r) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", r.getId());
        m.put("orderId", r.getOrderId());
        m.put("reviewerUserId", r.getReviewerUserId());
        m.put("revieweeUserId", r.getRevieweeUserId());
        m.put("reviewerRole", r.getReviewerRole());
        m.put("rating", r.getRating());
        m.put("content", r.getContent());
        m.put("visible", r.getVisible());
        m.put("createdAt", r.getCreatedAt());
        User reviewer = userService.getOrNull(r.getReviewerUserId());
        if (reviewer != null) m.put("reviewerNickname", reviewer.getNickname());
        User reviewee = userService.getOrNull(r.getRevieweeUserId());
        if (reviewee != null) m.put("revieweeNickname", reviewee.getNickname());
        return m;
    }

    @Data
    public static class ReviewRequest {
        private Integer rating;
        private String content;
    }
}
