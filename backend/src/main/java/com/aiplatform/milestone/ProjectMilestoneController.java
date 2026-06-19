package com.aiplatform.milestone;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProjectMilestoneController {

    private final ProjectMilestoneService service;

    @GetMapping("/api/orders/{orderId}/milestones")
    public ApiResponse<List<ProjectMilestone>> list(@PathVariable Long orderId) {
        return ApiResponse.ok(service.list(
                SecurityContextHelper.currentUserId(),
                SecurityContextHelper.currentRole(),
                orderId
        ));
    }

    @PutMapping("/api/client/orders/{orderId}/milestones")
    public ApiResponse<List<ProjectMilestone>> replace(
            @PathVariable Long orderId,
            @RequestBody List<ProjectMilestoneService.MilestoneRequest> reqs
    ) {
        return ApiResponse.ok(service.replace(SecurityContextHelper.currentUserId(), orderId, reqs));
    }

    @PutMapping("/api/dev/milestones/{id}/submit")
    public ApiResponse<ProjectMilestone> submit(
            @PathVariable Long id,
            @RequestBody ProjectMilestoneService.DeliveryRequest req
    ) {
        return ApiResponse.ok(service.submit(SecurityContextHelper.currentUserId(), id, req));
    }

    @PutMapping("/api/client/milestones/{id}/accept")
    public ApiResponse<ProjectMilestone> accept(@PathVariable Long id) {
        return ApiResponse.ok(service.accept(SecurityContextHelper.currentUserId(), id));
    }

    @PutMapping("/api/client/milestones/{id}/reject")
    public ApiResponse<ProjectMilestone> reject(
            @PathVariable Long id,
            @RequestBody ProjectMilestoneService.RejectRequest req
    ) {
        return ApiResponse.ok(service.reject(SecurityContextHelper.currentUserId(), id, req));
    }
}
