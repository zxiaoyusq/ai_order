package com.aiplatform.servicepackage;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ServicePackageController {

    private final ServicePackageService service;

    @GetMapping("/api/services")
    public ApiResponse<PageResult<Map<String, Object>>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(service.listPublic(keyword, category, page, pageSize));
    }

    @GetMapping("/api/services/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @GetMapping("/api/developer/services")
    public ApiResponse<PageResult<Map<String, Object>>> mine(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.listMine(uid, page, pageSize));
    }

    @PostMapping("/api/developer/services")
    public ApiResponse<Map<String, Object>> create(@RequestBody ServicePackage in) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.create(uid, in)));
    }

    @PutMapping("/api/developer/services/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable Long id, @RequestBody ServicePackage in) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.update(uid, id, in)));
    }

    @DeleteMapping("/api/developer/services/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        service.delete(uid, id);
        return ApiResponse.ok();
    }

    @PutMapping("/api/developer/services/{id}/publish")
    public ApiResponse<Map<String, Object>> publish(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.publish(uid, id)));
    }

    @PutMapping("/api/developer/services/{id}/offline")
    public ApiResponse<Map<String, Object>> offline(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.offline(uid, id)));
    }
}
