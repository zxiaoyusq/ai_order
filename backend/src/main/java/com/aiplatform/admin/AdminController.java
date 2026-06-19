package com.aiplatform.admin;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;

    @GetMapping("/users")
    public ApiResponse<PageResult<Map<String, Object>>> users(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listUsers(role, keyword, page, pageSize));
    }

    @PutMapping("/users/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        service.disableUser(id);
        return ApiResponse.ok();
    }

    @PutMapping("/users/{id}/enable")
    public ApiResponse<Void> enable(@PathVariable Long id) {
        service.enableUser(id);
        return ApiResponse.ok();
    }

    @GetMapping("/developers")
    public ApiResponse<PageResult<Map<String, Object>>> developers(
            @RequestParam(required = false) String auditStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listDeveloperProfiles(auditStatus, page, pageSize));
    }

    @PutMapping("/developers/{id}/approve")
    public ApiResponse<Void> approveDev(@PathVariable Long id) {
        service.auditDeveloper(id, true);
        return ApiResponse.ok();
    }

    @PutMapping("/developers/{id}/reject")
    public ApiResponse<Void> rejectDev(@PathVariable Long id) {
        service.auditDeveloper(id, false);
        return ApiResponse.ok();
    }

    @GetMapping("/services")
    public ApiResponse<PageResult<Map<String, Object>>> services(
            @RequestParam(required = false) String auditStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listServices(auditStatus, page, pageSize));
    }

    @PutMapping("/services/{id}/approve")
    public ApiResponse<Void> approveService(@PathVariable Long id) {
        service.auditService(id, true);
        return ApiResponse.ok();
    }

    @PutMapping("/services/{id}/reject")
    public ApiResponse<Void> rejectService(@PathVariable Long id) {
        service.auditService(id, false);
        return ApiResponse.ok();
    }

    @GetMapping("/demands")
    public ApiResponse<PageResult<Map<String, Object>>> demands(
            @RequestParam(required = false) String auditStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listDemands(auditStatus, page, pageSize));
    }

    @PutMapping("/demands/{id}/approve")
    public ApiResponse<Void> approveDemand(@PathVariable Long id) {
        service.auditDemand(id, true);
        return ApiResponse.ok();
    }

    @PutMapping("/demands/{id}/reject")
    public ApiResponse<Void> rejectDemand(@PathVariable Long id) {
        service.auditDemand(id, false);
        return ApiResponse.ok();
    }

    @GetMapping("/orders")
    public ApiResponse<PageResult<Map<String, Object>>> orders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listOrders(page, pageSize));
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(service.dashboard());
    }

    @GetMapping("/finance/payment-orders")
    public ApiResponse<PageResult<Map<String, Object>>> paymentOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.paymentService().listPaymentOrders(page, pageSize));
    }

    @GetMapping("/finance/transactions")
    public ApiResponse<PageResult<Map<String, Object>>> transactions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.paymentService().listTransactions(page, pageSize));
    }

    @GetMapping("/finance/commissions")
    public ApiResponse<PageResult<Map<String, Object>>> commissions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.paymentService().listCommissions(page, pageSize));
    }

    @GetMapping("/finance/withdraws")
    public ApiResponse<?> withdraws(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.paymentService().listWithdraws(page, pageSize));
    }
}
