package com.aiplatform.admin;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.PageResult;
import com.aiplatform.demand.Demand;
import com.aiplatform.demand.mapper.DemandMapper;
import com.aiplatform.developer.DeveloperProfile;
import com.aiplatform.developer.DeveloperService;
import com.aiplatform.developer.mapper.DeveloperProfileMapper;
import com.aiplatform.order.ProjectOrderService;
import com.aiplatform.order.ProjectOrder;
import com.aiplatform.order.mapper.ProjectOrderMapper;
import com.aiplatform.payment.PaymentService;
import com.aiplatform.payment.mapper.PlatformCommissionMapper;
import com.aiplatform.quote.mapper.QuoteMapper;
import com.aiplatform.servicepackage.ServicePackage;
import com.aiplatform.servicepackage.ServicePackageService;
import com.aiplatform.servicepackage.mapper.ServicePackageMapper;
import com.aiplatform.user.User;
import com.aiplatform.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final DeveloperProfileMapper developerProfileMapper;
    private final DeveloperService developerService;
    private final ServicePackageMapper servicePackageMapper;
    private final ServicePackageService servicePackageService;
    private final DemandMapper demandMapper;
    private final ProjectOrderService projectOrderService;
    private final ProjectOrderMapper projectOrderMapper;
    private final QuoteMapper quoteMapper;
    private final PlatformCommissionMapper commissionMapper;
    private final PaymentService paymentService;

    // ---------------- users ----------------
    public PageResult<Map<String, Object>> listUsers(String role, String keyword, int page, int pageSize) {
        Page<User> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        if (role != null && !role.isBlank()) w.eq(User::getRole, role);
        if (keyword != null && !keyword.isBlank()) {
            String k = "%" + keyword.toLowerCase() + "%";
            w.and(x -> x
                    .apply("LOWER(username) LIKE {0}", k)
                    .or().apply("LOWER(nickname) LIKE {0}", k));
        }
        w.orderByDesc(User::getCreatedAt);
        IPage<User> res = userMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (User u : res.getRecords()) list.add(userVo(u));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public Map<String, Object> userVo(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("nickname", u.getNickname());
        m.put("avatarUrl", u.getAvatarUrl());
        m.put("role", u.getRole());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("status", u.getStatus());
        m.put("createdAt", u.getCreatedAt());
        return m;
    }

    public void disableUser(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw new BizException(ErrorCode.NOT_FOUND);
        u.setStatus("DISABLED");
        u.setUpdatedAt(OffsetDateTime.now());
        userMapper.updateById(u);
    }

    public void enableUser(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw new BizException(ErrorCode.NOT_FOUND);
        u.setStatus("ACTIVE");
        u.setUpdatedAt(OffsetDateTime.now());
        userMapper.updateById(u);
    }

    // ---------------- developer profiles ----------------
    public PageResult<Map<String, Object>> listDeveloperProfiles(String auditStatus, int page, int pageSize) {
        Page<DeveloperProfile> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<DeveloperProfile> w = new LambdaQueryWrapper<>();
        if (auditStatus != null && !auditStatus.isBlank()) w.eq(DeveloperProfile::getAuditStatus, auditStatus);
        w.orderByDesc(DeveloperProfile::getUpdatedAt);
        IPage<DeveloperProfile> res = developerProfileMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (DeveloperProfile dp : res.getRecords()) list.add(developerService.toVo(dp));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public void auditDeveloper(Long id, boolean approved) {
        DeveloperProfile dp = developerProfileMapper.selectById(id);
        if (dp == null) throw new BizException(ErrorCode.NOT_FOUND);
        dp.setAuditStatus(approved ? "APPROVED" : "REJECTED");
        dp.setUpdatedAt(OffsetDateTime.now());
        developerProfileMapper.updateById(dp);
    }

    // ---------------- services ----------------
    public PageResult<Map<String, Object>> listServices(String auditStatus, int page, int pageSize) {
        Page<ServicePackage> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ServicePackage> w = new LambdaQueryWrapper<>();
        if (auditStatus != null && !auditStatus.isBlank()) w.eq(ServicePackage::getAuditStatus, auditStatus);
        w.orderByDesc(ServicePackage::getUpdatedAt);
        IPage<ServicePackage> res = servicePackageMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (ServicePackage sp : res.getRecords()) list.add(servicePackageService.toVo(sp));
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public void auditService(Long id, boolean approved) {
        ServicePackage sp = servicePackageMapper.selectById(id);
        if (sp == null) throw new BizException(ErrorCode.NOT_FOUND);
        sp.setAuditStatus(approved ? "APPROVED" : "REJECTED");
        if (approved && "DRAFT".equals(sp.getStatus())) {
            sp.setStatus("ONLINE");
        }
        sp.setUpdatedAt(OffsetDateTime.now());
        servicePackageMapper.updateById(sp);
    }

    // ---------------- demands ----------------
    public PageResult<Map<String, Object>> listDemands(String auditStatus, int page, int pageSize) {
        Page<Demand> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<Demand> w = new LambdaQueryWrapper<>();
        if (auditStatus != null && !auditStatus.isBlank()) w.eq(Demand::getAuditStatus, auditStatus);
        w.orderByDesc(Demand::getUpdatedAt);
        IPage<Demand> res = demandMapper.selectPage(p, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Demand d : res.getRecords()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", d.getId());
            m.put("clientUserId", d.getClientUserId());
            m.put("title", d.getTitle());
            m.put("category", d.getCategory());
            m.put("description", d.getDescription());
            m.put("status", d.getStatus());
            m.put("auditStatus", d.getAuditStatus());
            m.put("createdAt", d.getCreatedAt());
            m.put("updatedAt", d.getUpdatedAt());
            m.put("budgetMin", d.getBudgetMin());
            m.put("budgetMax", d.getBudgetMax());
            m.put("skills", d.getSkills());
            User u = userMapper.selectById(d.getClientUserId());
            if (u != null) {
                m.put("clientUsername", u.getUsername());
                m.put("clientNickname", u.getNickname());
            }
            list.add(m);
        }
        return PageResult.of(list, res.getTotal(), page, pageSize);
    }

    public void auditDemand(Long id, boolean approved) {
        Demand d = demandMapper.selectById(id);
        if (d == null) throw new BizException(ErrorCode.NOT_FOUND);
        d.setAuditStatus(approved ? "APPROVED" : "REJECTED");
        if (approved && "DRAFT".equals(d.getStatus())) {
            d.setStatus("PUBLISHED");
        }
        d.setUpdatedAt(OffsetDateTime.now());
        demandMapper.updateById(d);
    }

    public PageResult<Map<String, Object>> listOrders(int page, int pageSize) {
        return projectOrderService.listAdmin(page, pageSize);
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> m = new HashMap<>();
        m.put("userCount", userMapper.selectCount(null));
        m.put("developerCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "DEVELOPER")));
        m.put("clientCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "CLIENT")));
        m.put("demandCount", demandMapper.selectCount(null));
        m.put("serviceCount", servicePackageMapper.selectCount(null));
        m.put("quoteCount", quoteMapper.selectCount(null));
        m.put("orderCount", projectOrderMapper.selectCount(null));
        m.put("completedOrderCount", projectOrderMapper.selectCount(new LambdaQueryWrapper<ProjectOrder>().eq(ProjectOrder::getStatus, "COMPLETED")));
        List<ProjectOrder> paidOrders = projectOrderMapper.selectList(new LambdaQueryWrapper<ProjectOrder>()
                .in(ProjectOrder::getStatus, List.of("PAID_ESCROW", "IN_PROGRESS", "WAIT_ACCEPTANCE", "COMPLETED")));
        BigDecimal gmv = BigDecimal.ZERO;
        for (ProjectOrder o : paidOrders) if (o.getAmount() != null) gmv = gmv.add(o.getAmount());
        m.put("gmv", gmv);
        BigDecimal commission = BigDecimal.ZERO;
        for (var c : commissionMapper.selectList(null)) {
            if (c.getCommissionAmount() != null) commission = commission.add(c.getCommissionAmount());
        }
        m.put("platformCommission", commission);
        return m;
    }

    public PaymentService paymentService() {
        return paymentService;
    }
}
