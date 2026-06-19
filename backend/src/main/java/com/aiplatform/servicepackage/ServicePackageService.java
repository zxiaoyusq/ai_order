package com.aiplatform.servicepackage;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.developer.DeveloperProfile;
import com.aiplatform.developer.DeveloperService;
import com.aiplatform.ops.OpsLogService;
import com.aiplatform.servicepackage.mapper.ServicePackageMapper;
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
public class ServicePackageService {

    private final ServicePackageMapper mapper;
    private final UserService userService;
    private final DeveloperService developerService;
    private final OpsLogService opsLogService;

    public ServicePackage create(Long uid, ServicePackage in) {
        in.setId(null);
        in.setDeveloperUserId(uid);
        in.setStatus(in.getStatus() == null ? "DRAFT" : in.getStatus());
        in.setAuditStatus("PENDING");
        in.setCreatedAt(OffsetDateTime.now());
        in.setUpdatedAt(OffsetDateTime.now());
        mapper.insert(in);
        opsLogService.audit(uid, "DEVELOPER", "CREATE_SERVICE", "service_package", in.getId());
        return in;
    }

    public ServicePackage update(Long uid, Long id, ServicePackage in) {
        ServicePackage exist = getRequired(id);
        ensureOwner(uid, exist);
        exist.setTitle(in.getTitle());
        exist.setCategory(in.getCategory());
        exist.setDescription(in.getDescription());
        exist.setDeliverables(in.getDeliverables());
        exist.setExclusions(in.getExclusions());
        exist.setPrice(in.getPrice());
        exist.setDeliveryDays(in.getDeliveryDays());
        exist.setAfterSales(in.getAfterSales());
        exist.setAuditStatus("PENDING");
        exist.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(exist);
        opsLogService.audit(uid, "DEVELOPER", "UPDATE_SERVICE", "service_package", id);
        return exist;
    }

    public void delete(Long uid, Long id) {
        ServicePackage exist = getRequired(id);
        ensureOwner(uid, exist);
        mapper.deleteById(id);
    }

    public ServicePackage publish(Long uid, Long id) {
        ServicePackage exist = getRequired(id);
        ensureOwner(uid, exist);
        exist.setStatus("ONLINE");
        exist.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(exist);
        opsLogService.audit(uid, "DEVELOPER", "PUBLISH_SERVICE", "service_package", id);
        opsLogService.event(uid, "PUBLISH_SERVICE", "service_package", id);
        return exist;
    }

    public ServicePackage offline(Long uid, Long id) {
        ServicePackage exist = getRequired(id);
        ensureOwner(uid, exist);
        exist.setStatus("OFFLINE");
        exist.setUpdatedAt(OffsetDateTime.now());
        mapper.updateById(exist);
        return exist;
    }

    public ServicePackage getRequired(Long id) {
        ServicePackage e = mapper.selectById(id);
        if (e == null) throw new BizException(ErrorCode.NOT_FOUND, "服务不存在");
        return e;
    }

    private void ensureOwner(Long uid, ServicePackage sp) {
        if (!sp.getDeveloperUserId().equals(uid)) throw new BizException(ErrorCode.FORBIDDEN);
    }

    public PageResult<Map<String, Object>> listPublic(String keyword, String category, int page, int pageSize) {
        Page<ServicePackage> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ServicePackage> w = new LambdaQueryWrapper<>();
        w.eq(ServicePackage::getAuditStatus, "APPROVED")
                .eq(ServicePackage::getStatus, "ONLINE");
        if (keyword != null && !keyword.isBlank()) {
            w.apply("to_tsvector('simple', coalesce(title,'') || ' ' || coalesce(category,'') || ' ' || coalesce(description,'') || ' ' || coalesce(deliverables,'')) @@ plainto_tsquery('simple', {0})", keyword);
        }
        if (category != null && !category.isBlank()) {
            w.eq(ServicePackage::getCategory, category);
        }
        w.orderByDesc(ServicePackage::getUpdatedAt);
        IPage<ServicePackage> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (ServicePackage sp : res.getRecords()) list.add(toVo(sp));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public PageResult<Map<String, Object>> listMine(Long uid, int page, int pageSize) {
        Page<ServicePackage> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ServicePackage> w = new LambdaQueryWrapper<>();
        w.eq(ServicePackage::getDeveloperUserId, uid).orderByDesc(ServicePackage::getUpdatedAt);
        IPage<ServicePackage> res = mapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (ServicePackage sp : res.getRecords()) list.add(toVo(sp));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> detail(Long id) {
        return toVo(getRequired(id));
    }

    public Map<String, Object> toVo(ServicePackage sp) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", sp.getId());
        m.put("developerUserId", sp.getDeveloperUserId());
        m.put("title", sp.getTitle());
        m.put("category", sp.getCategory());
        m.put("description", sp.getDescription());
        m.put("deliverables", sp.getDeliverables());
        m.put("exclusions", sp.getExclusions());
        m.put("price", sp.getPrice());
        m.put("deliveryDays", sp.getDeliveryDays());
        m.put("afterSales", sp.getAfterSales());
        m.put("status", sp.getStatus());
        m.put("auditStatus", sp.getAuditStatus());
        m.put("createdAt", sp.getCreatedAt());
        m.put("updatedAt", sp.getUpdatedAt());
        User u = userService.getOrNull(sp.getDeveloperUserId());
        if (u != null) {
            m.put("developerUsername", u.getUsername());
            m.put("developerNickname", u.getNickname());
            m.put("developerAvatarUrl", u.getAvatarUrl());
        }
        DeveloperProfile dp = developerService.getMineOrNull(sp.getDeveloperUserId());
        if (dp != null) {
            m.put("developerTitle", dp.getTitle());
            m.put("developerRating", dp.getRating());
        }
        return m;
    }
}
