package com.aiplatform.message;

import com.aiplatform.common.ApiResponse;
import com.aiplatform.common.SecurityContextHelper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MessageController {

    private final MessageService service;

    @GetMapping("/api/conversations")
    public ApiResponse<List<Map<String, Object>>> list() {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.listConversations(uid));
    }

    @PostMapping("/api/conversations")
    public ApiResponse<Map<String, Object>> open(@RequestBody OpenConversationRequest req) {
        Long uid = SecurityContextHelper.currentUserId();
        String role = SecurityContextHelper.currentRole();
        Conversation c = service.openConversation(uid, role,
                req.getClientUserId(), req.getDeveloperUserId(),
                req.getDemandId(), req.getServicePackageId());
        return ApiResponse.ok(service.toConversationVo(c, uid));
    }

    @GetMapping("/api/conversations/{id}/messages")
    public ApiResponse<List<Map<String, Object>>> messages(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.listMessages(uid, id));
    }

    @PostMapping("/api/conversations/{id}/messages")
    public ApiResponse<Map<String, Object>> send(@PathVariable Long id, @RequestBody SendMessageRequest req) {
        Long uid = SecurityContextHelper.currentUserId();
        return ApiResponse.ok(service.sendMessage(uid, id, req.getContent(), req.getMessageType(), req.getCardRefId()));
    }

    @PutMapping("/api/conversations/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id) {
        Long uid = SecurityContextHelper.currentUserId();
        service.markRead(uid, id);
        return ApiResponse.ok();
    }

    @Data
    public static class OpenConversationRequest {
        private Long clientUserId;
        private Long developerUserId;
        private Long demandId;
        private Long servicePackageId;
    }

    @Data
    public static class SendMessageRequest {
        private String content;
        private String messageType;
        private Long cardRefId;
    }
}
