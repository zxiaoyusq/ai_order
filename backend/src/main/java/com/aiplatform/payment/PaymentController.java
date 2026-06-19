package com.aiplatform.payment;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    @PostMapping("/orders")
    public ApiResponse<Map<String, Object>> create(@RequestBody PaymentService.CreatePaymentOrderRequest req) {
        return ApiResponse.ok(service.createPaymentOrder(SecurityContextHelper.currentUserId(), req));
    }

    @PostMapping("/callback")
    public ApiResponse<Map<String, Object>> callback(@RequestBody PaymentService.PaymentCallbackRequest req) {
        return ApiResponse.ok(service.callback(req));
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(
                SecurityContextHelper.currentUserId(),
                SecurityContextHelper.currentRole(),
                id
        ));
    }
}
