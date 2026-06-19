package com.aiplatform.message;

import com.aiplatform.common.AuthUser;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class MessageWsController {

    private final MessageService messageService;

    @MessageMapping("/chat.send")
    public void send(WsSendMessageRequest req, Principal principal) {
        if (principal == null || !(principal instanceof org.springframework.security.core.Authentication auth)
                || !(auth.getPrincipal() instanceof AuthUser user)) {
            return;
        }
        messageService.sendMessage(user.userId(), req.getConversationId(), req.getContent(), req.getMessageType(), req.getCardRefId());
    }

    @Data
    public static class WsSendMessageRequest {
        private Long conversationId;
        private String content;
        private String messageType;
        private Long cardRefId;
    }
}
