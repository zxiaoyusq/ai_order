package com.aiplatform.demand;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.demand.mapper.DemandMapper;
import com.aiplatform.developer.DeveloperProfile;
import com.aiplatform.developer.DeveloperService;
import com.aiplatform.developer.mapper.DeveloperProfileMapper;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.review.ClientStats;
import com.aiplatform.review.mapper.ClientStatsMapper;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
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
public class DemandService {

    private final DemandMapper mapper;
    private final UserService userService;
    private final DeveloperProfileMapper developerProfileMapper;
    private final DeveloperService developerService;
    private final ClientStatsMapper clientStatsMapper;
    private final OpsLogService opsLogService;

    public Demand create(Long uid, Demand in) {
        in.setId(null);
        in.setClientUserId(uid);
        in.setStatus(in.getStatus() == null ? "DRAFT" : in.getStatus());
        in.setAuditStatus("PENDING");
        in.setRemote(in.getRemote() == null ? Boolean.TRUE : in.getRemote());
        in.setCreatedAt(OffsetDateTime.now());
        in.setUpdatedAt(OffsetDateTime.now());
        mapper.insert(in);
        refreshClientDemandCount(uid);
        opsLogService.audit(uid, "CLIENT", "CREATE_DEMAND", "demand", in.getId());
        opsLogService.event(uid, "CREATE_DEMAND", "demand", in.getId());
        return in;
    }

    public Demand update(Long uid, Long id, Demand in) {
        Demand exist = getRequired(id);
        ensureOwner(uid, exist);
        exist.setTitle(in.getTitle());
        exist.setCategory(in.getCategory());
        exist.setDescription(in.getDescription());
        exist.setSkills(in.getSkills());
        exist.setBudgetMin(in.getBudgetMin());
        exist.setBudgetMax(in.getBudgetMax());
        exist.setExpectedDeliveryDays(in.getExpectedDeliveryDays());
        if (in.getRemote() != null) exist.setRemote(in.getRemote());
        exist.setAuditStatus("PENDING");
        exist.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(exist);
        opsLogService.audit(uid, "CLIENT", "UPDATE_DEMAND", "demand", id);
        return exist;
    }

    public void delete(Long uid, Long id) {
        Demand exist = getRequired(id);
        ensureOwner(uid, exist);
        mapper.deleteById(id);
    }

    public Demand publish(Long uid, Long id) {
        Demand exist = getRequired(id);
        ensureOwner(uid, exist);
        exist.setStatus("PUBLISHED");
        exist.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(exist);
        opsLogService.audit(uid, "CLIENT", "PUBLISH_DEMAND", "demand", id);
        opsLogService.event(uid, "PUBLISH_DEMAND", "demand", id);
        return exist;
    }

    public Demand close(Long uid, Long id) {
        Demand exist = getRequired(id);
        ensureOwner(uid, exist);
        exist.setStatus("CLOSED");
        exist.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(exist);
        return exist;
    }

    public Demand getRequired(Long id) {
        Demand d = mapper.selectById(id);
        if (d == null) throw new BizException(ErrorCode.NOT_FOUND, "需求不存在");
        return d;
    }

    private void ensureOwner(Long uid, Demand d) {
        if (!d.getClientUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
    }

    public PageResult<Map<String, Object>> listPublic(String keyword, String category, int page, int pageSize) {
        Page<Demand> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Demand> w = new LambdaQueryWrapper<>();
        w.eq(Demand::getAuditStatus, "APPROVED")
                .in(Demand::getStatus, List.of("PUBLISHED", "COMMUNICATING"));
        if (keyword != null && !keyword.isBlank()) {
            w.apply("to_tsvector('simple', coalesce(title,'') || ' ' || coalesce(category,'') || ' ' || coalesce(description,'') || ' ' || coalesce(skills,'')) @@ plainto_tsquery('simple', {0})", keyword);
        }
        if (category != null && !category.isBlank()) {
            w.eq(Demand::getCategory, category);
        }
        w.orderByDesc(Demand::getCreatedAt);
        IPage<Demand> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Demand d : res.getRecords()) list.add(toVo(d));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<Map<String, Object>> listMine(Long uid, int page, int pageSize) {
        Page<Demand> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Demand> w = new LambdaQueryWrapper<>();
        w.eq(Demand::getClientUserId, uid).orderByDesc(Demand::getUpdatedAt);
        IPage<Demand> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Demand d : res.getRecords()) list.add(toVo(d));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> detail(Long id) {
        return toVo(getRequired(id));
    }

    public PageResult<Map<String, Object>> recommendDevelopers(Long demandId, int page, int pageSize) {
        Demand d = getRequired(demandId);
        Page<DeveloperProfile> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<DeveloperProfile> w = new LambdaQueryWrapper<>();
        w.eq(DeveloperProfile::getAuditStatus, "APPROVED");
        String keyword = ((d.getSkills() == null ? "" : d.getSkills()) + " " + d.getCategory()).trim();
        if (!keyword.isBlank()) {
            w.apply("to_tsvector('simple', coalesce(title,'') || ' ' || coalesce(bio,'') || ' ' || coalesce(skills,'') || ' ' || coalesce(service_categories,'')) @@ plainto_tsquery('simple', {0})", keyword.replace(",", " ").replace("，", " "));
        }
        w.orderByDesc(DeveloperProfile::getRating).orderByDesc(DeveloperProfile::getUpdatedAt);
        IPage<DeveloperProfile> res = developerProfileMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (DeveloperProfile dp : res.getRecords()) list.add(developerService.toVo(dp));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> toVo(Demand d) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", d.getId());
        m.put("clientUserId", d.getClientUserId());
        m.put("title", d.getTitle());
        m.put("category", d.getCategory());
        m.put("description", d.getDescription());
        m.put("skills", d.getSkills());
        m.put("budgetMin", d.getBudgetMin());
        m.put("budgetMax", d.getBudgetMax());
        m.put("expectedDeliveryDays", d.getExpectedDeliveryDays());
        m.put("remote", d.getRemote());
        m.put("status", d.getStatus());
        m.put("auditStatus", d.getAuditStatus());
        m.put("createdAt", d.getCreatedAt());
        m.put("updatedAt", d.getUpdatedAt());
        User u = userService.getOrNull(d.getClientUserId());
        if (u != null) {
            m.put("clientUsername", u.getUsername());
            m.put("clientNickname", u.getNickname());
            m.put("clientAvatarUrl", u.getAvatarUrl());
        }
        return m;
    }

    public void updateStatus(Long id, String status) {
        Demand d = getRequired(id);
        d.setStatus(status);
        d.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(d);
    }

    private void refreshClientDemandCount(Long uid) {
        ClientStats stats = clientStatsMapper.selectById(uid);
        if (stats == null) {
            stats = new ClientStats();
            stats.setClientUserId(uid);
            stats.setCompletedOrderCount(0);
            stats.setCancelledOrderCount(0);
            stats.setCancelRate(java.math.BigDecimal.ZERO);
            stats.setReviewCount(0);
            stats.setRating(java.math.BigDecimal.ZERO);
            stats.setUpdatedAt(OffsetDateTime.now());
            stats.setDemandCount(mapper.selectCount(new LambdaQueryWrapper<Demand>().eq(Demand::getClientUserId, uid)).intValue());
            clientStatsMapper.insert(stats);
            return;
        }
        stats.setDemandCount(mapper.selectCount(new LambdaQueryWrapper<Demand>().eq(Demand::getClientUserId, uid)).intValue());
        stats.setUpdatedAt(OffsetDateTime.now());
        clientStatsMapper.updateById(stats);
    }
}
