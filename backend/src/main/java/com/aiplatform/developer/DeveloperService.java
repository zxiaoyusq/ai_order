package com.aiplatform.developer;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.demand.Demand;
import com.aiplatform.demand.mapper.DemandMapper;
import com.aiplatform.developer.mapper.DeveloperProfileMapper;
import com.aiplatform.review.DeveloperStats;
import com.aiplatform.review.ReviewService;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import com.aiplatform.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeveloperService {

    private final DeveloperProfileMapper profileMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final DemandMapper demandMapper;
    private final ReviewService reviewService;

    public DeveloperProfile getMineOrNull(Long userId) {
        return profileMapper.selectOne(new LambdaQueryWrapper<DeveloperProfile>().eq(DeveloperProfile::getUserId, userId));
    }

    public DeveloperProfile saveOrUpdateMine(Long userId, DeveloperProfile in) {
        DeveloperProfile exist = getMineOrNull(userId);
        if (exist == null) {
            in.setId(null);
            in.setUserId(userId);
            in.setAuditStatus("PENDING");
            in.setRating(in.getRating() == null ? new java.math.BigDecimal("0") : in.getRating());
            in.setYearsOfExperience(in.getYearsOfExperience() == null ? 0 : in.getYearsOfExperience());
            in.setAvailableStatus(in.getAvailableStatus() == null ? "AVAILABLE" : in.getAvailableStatus());
            in.setCreatedAt(OffsetDateTime.now());
            in.setUpdatedAt(OffsetDateTime.now());
            profileMapper.insert(in);
            return in;
        } else {
            exist.setTitle(in.getTitle());
            exist.setBio(in.getBio());
            exist.setSkills(in.getSkills());
            exist.setServiceCategories(in.getServiceCategories());
            exist.setYearsOfExperience(in.getYearsOfExperience() == null ? exist.getYearsOfExperience() : in.getYearsOfExperience());
            exist.setPriceMin(in.getPriceMin());
            exist.setPriceMax(in.getPriceMax());
            exist.setAvailableStatus(in.getAvailableStatus() == null ? exist.getAvailableStatus() : in.getAvailableStatus());
            exist.setLocation(in.getLocation());
            exist.setCaseDescription(in.getCaseDescription());
            exist.setAuditStatus("PENDING");
            exist.setUpdatedAt(OffsetDateTime.now());
            profileMapper.updateById(exist);
            return exist;
        }
    }

    public PageResult<Map<String, Object>> listPublic(String keyword, String category, int page, int pageSize) {
        Page<DeveloperProfile> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<DeveloperProfile> w = new LambdaQueryWrapper<>();
        w.eq(DeveloperProfile::getAuditStatus, "APPROVED");
        if (keyword != null && !keyword.isBlank()) {
            w.apply("to_tsvector('simple', coalesce(title,'') || ' ' || coalesce(bio,'') || ' ' || coalesce(skills,'') || ' ' || coalesce(service_categories,'')) @@ plainto_tsquery('simple', {0})", keyword);
        }
        if (category != null && !category.isBlank()) {
            String c = "%" + category.toLowerCase() + "%";
            w.apply("LOWER(service_categories) LIKE {0}", c);
        }
        w.orderByDesc(DeveloperProfile::getUpdatedAt);
        IPage<DeveloperProfile> res = profileMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (DeveloperProfile dp : res.getRecords()) {
            list.add(toVo(dp));
        }
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<Map<String, Object>> recommendedDemands(Long developerUid, int page, int pageSize) {
        DeveloperProfile profile = getMineOrNull(developerUid);
        Page<Demand> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Demand> w = new LambdaQueryWrapper<>();
        w.eq(Demand::getAuditStatus, "APPROVED")
                .in(Demand::getStatus, List.of("PUBLISHED", "COMMUNICATING"));
        if (profile != null && profile.getSkills() != null && !profile.getSkills().isBlank()) {
            String keyword = profile.getSkills().replace(",", " ").replace("，", " ");
            w.apply("to_tsvector('simple', coalesce(title,'') || ' ' || coalesce(category,'') || ' ' || coalesce(description,'') || ' ' || coalesce(skills,'')) @@ plainto_tsquery('simple', {0})", keyword);
        }
        w.orderByDesc(Demand::getCreatedAt);
        IPage<Demand> res = demandMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Demand d : res.getRecords()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", d.getId());
            m.put("title", d.getTitle());
            m.put("category", d.getCategory());
            m.put("skills", d.getSkills());
            m.put("budgetMin", d.getBudgetMin());
            m.put("budgetMax", d.getBudgetMax());
            m.put("createdAt", d.getCreatedAt());
            list.add(m);
        }
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> detail(Long userId) {
        DeveloperProfile dp = getMineOrNull(userId);
        if (dp == null) throw new BizException(ErrorCode.NOT_FOUND, "工程师不存在");
        return toVo(dp);
    }

    public DeveloperProfile getRequiredApproved(Long userId) {
        DeveloperProfile dp = getMineOrNull(userId);
        if (dp == null || !"APPROVED".equals(dp.getAuditStatus())) {
            throw new BizException(ErrorCode.DEVELOPER_NOT_AUDIT);
        }
        return dp;
    }

    public Map<String, Object> toVo(DeveloperProfile dp) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", dp.getId());
        m.put("userId", dp.getUserId());
        m.put("title", dp.getTitle());
        m.put("bio", dp.getBio());
        m.put("skills", dp.getSkills());
        m.put("serviceCategories", dp.getServiceCategories());
        m.put("yearsOfExperience", dp.getYearsOfExperience());
        m.put("priceMin", dp.getPriceMin());
        m.put("priceMax", dp.getPriceMax());
        m.put("availableStatus", dp.getAvailableStatus());
        m.put("location", dp.getLocation());
        m.put("rating", dp.getRating());
        m.put("caseDescription", dp.getCaseDescription());
        m.put("auditStatus", dp.getAuditStatus());
        m.put("createdAt", dp.getCreatedAt());
        m.put("updatedAt", dp.getUpdatedAt());
        User u = userService.getOrNull(dp.getUserId());
        if (u != null) {
            m.put("username", u.getUsername());
            m.put("nickname", u.getNickname());
            m.put("avatarUrl", u.getAvatarUrl());
        }
        DeveloperStats stats = reviewService.getDeveloperStats(dp.getUserId());
        if (stats != null) {
            m.put("stats", stats);
            m.put("rating", stats.getRating());
            m.put("dealCount", stats.getDealCount());
            m.put("completionRate", stats.getCompletionRate());
            m.put("positiveRate", stats.getPositiveRate());
        }
        return m;
    }
}
