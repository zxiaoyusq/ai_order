package com.aiplatform.demand;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DemandController {

    private final DemandService service;

    @GetMapping("/api/demands")
    public ApiResponse<PageResult<Map<String, Object>>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listPublic(keyword, category, page, pageSize));
    }

    @GetMapping("/api/demands/{id}/recommended-developers")
    public ApiResponse<PageResult<Map<String, Object>>> recommendedDevelopers(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize
    ) {
        return ApiResponse.ok(service.recommendDevelopers(id, page, pageSize));
    }

    @GetMapping("/api/demands/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @GetMapping("/api/client/demands")
    public ApiResponse<PageResult<Map<String, Object>>> mine(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.listMine(uid, page, pageSize));
    }

    @PostMapping("/api/client/demands")
    public ApiResponse<Map<String, Object>> create(@RequestBody Demand in) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.create(uid, in)));
    }

    @PutMapping("/api/client/demands/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable Long id, @RequestBody Demand in) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.update(uid, id, in)));
    }

    @DeleteMapping("/api/client/demands/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        service.delete(uid, id);
        return ApiResponse.ok();
    }

    @PutMapping("/api/client/demands/{id}/publish")
    public ApiResponse<Map<String, Object>> publish(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.publish(uid, id)));
    }

    @PutMapping("/api/client/demands/{id}/close")
    public ApiResponse<Map<String, Object>> close(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.close(uid, id)));
    }
}
