package com.aiplatform.quote;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.PageResult;
import com.aiplatform.common.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteService service;

    @PostMapping("/api/dev/quotes")
    public ApiResponse<Map<String, Object>> submit(@RequestBody Quote in) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.toVo(service.submit(uid, in)));
    }

    @GetMapping("/api/dev/quotes")
    public ApiResponse<PageResult<Map<String, Object>>> mineDev(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.listForDeveloper(uid, page, pageSize));
    }

    @GetMapping("/api/client/quotes")
    public ApiResponse<PageResult<Map<String, Object>>> mineClient(
            @RequestParam(required = false) Long demandId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.listForClient(uid, demandId, page, pageSize));
    }

    @PutMapping("/api/client/quotes/{id}/accept")
    public ApiResponse<Map<String, Object>> accept(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.accept(uid, id));
    }

    @PutMapping("/api/client/quotes/{id}/reject")
    public ApiResponse<Map<String, Object>> reject(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.reject(uid, id));
    }

    @PutMapping("/api/dev/quotes/{id}/withdraw")
    public ApiResponse<Map<String, Object>> withdraw(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.withdraw(uid, id));
    }
}
