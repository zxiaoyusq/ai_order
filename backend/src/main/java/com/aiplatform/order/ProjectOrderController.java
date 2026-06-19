package com.aiplatform.order;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProjectOrderController {

    private final ProjectOrderService service;

    @GetMapping("/api/client/orders")
    public ApiResponse<PageResult<Map<String, Object>>> client(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listClient(SecurityContextHelper.currentUserId(), page, pageSize));
    }

    @GetMapping("/api/dev/orders")
    public ApiResponse<PageResult<Map<String, Object>>> dev(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listDeveloper(SecurityContextHelper.currentUserId(), page, pageSize));
    }

    @GetMapping("/api/orders/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(
                SecurityContextHelper.currentUserId(),
                SecurityContextHelper.currentRole(),
                id
        ));
    }

    @PutMapping("/api/orders/{id}/mock-pay")
    public ApiResponse<Map<String, Object>> mockPay(@PathVariable Long id) {
        return ApiResponse.ok(service.mockPay(SecurityContextHelper.currentUserId(), id));
    }

    @PutMapping("/api/orders/{id}/submit-delivery")
    public ApiResponse<Map<String, Object>> submitDelivery(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        String note = body == null ? null : (String) body.get("deliveryNote");
        return ApiResponse.ok(service.submitDelivery(SecurityContextHelper.currentUserId(), id, note));
    }

    @PutMapping("/api/orders/{id}/accept-delivery")
    public ApiResponse<Map<String, Object>> acceptDelivery(@PathVariable Long id) {
        return ApiResponse.ok(service.acceptDelivery(SecurityContextHelper.currentUserId(), id));
    }

    @PutMapping("/api/orders/{id}/cancel")
    public ApiResponse<Map<String, Object>> cancel(@PathVariable Long id) {
        return ApiResponse.ok(service.cancel(SecurityContextHelper.currentUserId(), id));
    }
}
