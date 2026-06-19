package com.aiplatform.review;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService service;

    @PostMapping("/api/orders/{orderId}/reviews")
    public ApiResponse<Map<String, Object>> create(
            @PathVariable Long orderId,
            @RequestBody ReviewService.ReviewRequest req
    ) {
        return ApiResponse.ok(service.create(
                SecurityContextHelper.currentUserId(),
                SecurityContextHelper.currentRole(),
                orderId,
                req
        ));
    }

    @GetMapping("/api/orders/{orderId}/reviews")
    public ApiResponse<List<Map<String, Object>>> list(@PathVariable Long orderId) {
        return ApiResponse.ok(service.listOrderReviews(
                SecurityContextHelper.currentUserId(),
                SecurityContextHelper.currentRole(),
                orderId
        ));
    }

    @GetMapping("/api/admin/reviews")
    public ApiResponse<PageResult<Map<String, Object>>> admin(
            @RequestParam(required = false) Boolean visible,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listAdmin(visible, page, pageSize));
    }

    @PutMapping("/api/admin/reviews/{id}/hide")
    public ApiResponse<Void> hide(@PathVariable Long id) {
        service.setVisible(id, false);
        return ApiResponse.ok();
    }

    @PutMapping("/api/admin/reviews/{id}/show")
    public ApiResponse<Void> show(@PathVariable Long id) {
        service.setVisible(id, true);
        return ApiResponse.ok();
    }
}
