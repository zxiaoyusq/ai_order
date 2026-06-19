package com.aiplatform.developer;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DeveloperController {

    private final DeveloperService developerService;

    @GetMapping("/api/developers")
    public ApiResponse<PageResult<Map<String, Object>>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(developerService.listPublic(keyword, category, page, pageSize));
    }

    @GetMapping("/api/developer/recommended-demands")
    public ApiResponse<PageResult<Map<String, Object>>> recommendedDemands(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize
    ) {
        return ApiResponse.ok(developerService.recommendedDemands(SecurityContextHelper.currentUserId(), page, pageSize));
    }

    @GetMapping("/api/developers/{userId}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long userId) {
        return ApiResponse.ok(developerService.detail(userId));
    }

    @GetMapping("/api/developer/profile")
    public ApiResponse<Map<String, Object>> mine() {
        Long uid = SecurityContextHelper.currentUserId();
        DeveloperProfile p = developerService.getMineOrNull(uid);
        return ApiResponse.ok(p == null ? null : developerService.toVo(p));
    }

    @PostMapping("/api/developer/profile")
    public ApiResponse<Map<String, Object>> create(@RequestBody DeveloperProfile in) {
        Long uid = SecurityContextHelper.currentUserId();
        DeveloperProfile p = developerService.saveOrUpdateMine(uid, in);
        return ApiResponse.ok(developerService.toVo(p));
    }

    @PutMapping("/api/developer/profile")
    public ApiResponse<Map<String, Object>> update(@RequestBody DeveloperProfile in) {
        Long uid = SecurityContextHelper.currentUserId();
        DeveloperProfile p = developerService.saveOrUpdateMine(uid, in);
        return ApiResponse.ok(developerService.toVo(p));
    }
}
