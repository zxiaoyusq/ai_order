package com.aiplatform.message;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.message.mapper.ConversationMapper;
import com.aiplatform.message.mapper.MessageMapper;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final UserService userService;
    private final ObjectProvider<SimpMessagingTemplate> messagingTemplateProvider;

    public Conversation openConversation(Long currentUid, String currentRole,
                                         Long clientUserId, Long developerUserId,
                                         Long demandId, Long servicePackageId) {
        if (clientUserId == null || developerUserId == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "缺少会话双方 id");
        }
        if (!currentUid.equals(clientUserId) && !currentUid.equals(developerUserId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        LambdaQueryWrapper<Conversation> w = new LambdaQueryWrapper<>();
        w.eq(Conversation::getClientUserId, clientUserId)
                .eq(Conversation::getDeveloperUserId, developerUserId);
        if (demandId != null) w.eq(Conversation::getDemandId, demandId);
        if (servicePackageId != null) w.eq(Conversation::getServicePackageId, servicePackageId);
        Conversation exist = conversationMapper.selectOne(w);
        if (exist != null) return exist;
        Conversation c = new Conversation();
        c.setClientUserId(clientUserId);
        c.setDeveloperUserId(developerUserId);
        c.setDemandId(demandId);
        c.setServicePackageId(servicePackageId);
        c.setCreatedAt(OffsetDateTime.now());
        c.setUpdatedAt(OffsetDateTime.now());
        conversationMapper.insert(c);
        return c;
    }

    public List<Map<String, Object>> listConversations(Long uid) {
        LambdaQueryWrapper<Conversation> w = new LambdaQueryWrapper<>();
        w.and(x -> x.eq(Conversation::getClientUserId, uid).or().eq(Conversation::getDeveloperUserId, uid))
                .orderByDesc(Conversation::getLastMessageAt);
        List<Conversation> list = conversationMapper.selectList(w);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Conversation c : list) result.add(toConversationVo(c, uid));
        return result;
    }

    public List<Map<String, Object>> listMessages(Long uid, Long conversationId) {
        Conversation c = mustGetConversation(uid, conversationId);
        LambdaQueryWrapper<Message> w = new LambdaQueryWrapper<>();
        w.eq(Message::getConversationId, c.getId()).orderByAsc(Message::getCreatedAt);
        List<Message> msgs = messageMapper.selectList(w);
        List<Map<String, Object>> r = new ArrayList<>();
        for (Message m : msgs) r.add(toMessageVo(m));
        return r;
    }

    public Map<String, Object> sendMessage(Long uid, Long conversationId, String content, String messageType, Long cardRefId) {
        Conversation c = mustGetConversation(uid, conversationId);
        Long receiver = uid.equals(c.getClientUserId()) ? c.getDeveloperUserId() : c.getClientUserId();
        Message m = new Message();
        m.setConversationId(c.getId());
        m.setSenderUserId(uid);
        m.setReceiverUserId(receiver);
        m.setMessageType(messageType == null ? "TEXT" : messageType);
        m.setContent(content);
        m.setCardRefId(cardRefId);
        m.setReadStatus(false);
        m.setCreatedAt(OffsetDateTime.now());
        messageMapper.insert(m);
        c.setLastMessage(content == null ? "" : (content.length() > 100 ? content.substring(0, 100) : content));
        c.setLastMessageAt(m.getCreatedAt());
        c.setUpdatedAt(OffsetDateTime.now());
        conversationMapper.updateById(c);
        Map<String, Object> vo = toMessageVo(m);
        broadcast(c, vo);
        return vo;
    }

    public void sendSystemMessage(Long clientUserId, Long developerUserId, Long demandId, Long servicePackageId,
                                  Long receiverUserId, String content, String messageType, Long cardRefId) {
        Long sender = receiverUserId.equals(clientUserId) ? developerUserId : clientUserId;
        Conversation c = openConversation(sender, null, clientUserId, developerUserId, demandId, servicePackageId);
        Message m = new Message();
        m.setConversationId(c.getId());
        m.setSenderUserId(sender);
        m.setReceiverUserId(receiverUserId);
        m.setMessageType(messageType == null ? "SYSTEM" : messageType);
        m.setContent(content);
        m.setCardRefId(cardRefId);
        m.setReadStatus(false);
        m.setCreatedAt(OffsetDateTime.now());
        messageMapper.insert(m);
        c.setLastMessage(content == null ? "" : (content.length() > 100 ? content.substring(0, 100) : content));
        c.setLastMessageAt(m.getCreatedAt());
        c.setUpdatedAt(OffsetDateTime.now());
        conversationMapper.updateById(c);
        broadcast(c, toMessageVo(m));
    }

    public void markRead(Long uid, Long conversationId) {
        Conversation c = mustGetConversation(uid, conversationId);
        LambdaUpdateWrapper<Message> u = new LambdaUpdateWrapper<>();
        u.eq(Message::getConversationId, c.getId())
                .eq(Message::getReceiverUserId, uid)
                .eq(Message::getReadStatus, false)
                .set(Message::getReadStatus, true);
        messageMapper.update(null, u);
    }

    private Conversation mustGetConversation(Long uid, Long conversationId) {
        Conversation c = conversationMapper.selectById(conversationId);
        if (c == null) throw new BizException(ErrorCode.NOT_FOUND, "会话不存在");
        if (!uid.equals(c.getClientUserId()) && !uid.equals(c.getDeveloperUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return c;
    }

    public Map<String, Object> toConversationVo(Conversation c, Long meUid) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", c.getId());
        m.put("clientUserId", c.getClientUserId());
        m.put("developerUserId", c.getDeveloperUserId());
        m.put("demandId", c.getDemandId());
        m.put("servicePackageId", c.getServicePackageId());
        m.put("lastMessage", c.getLastMessage());
        m.put("lastMessageAt", c.getLastMessageAt());
        m.put("createdAt", c.getCreatedAt());
        m.put("updatedAt", c.getUpdatedAt());
        Long otherId = meUid != null && meUid.equals(c.getClientUserId()) ? c.getDeveloperUserId() : c.getClientUserId();
        User o = userService.getOrNull(otherId);
        if (o != null) {
            m.put("otherUserId", o.getId());
            m.put("otherUsername", o.getUsername());
            m.put("otherNickname", o.getNickname());
            m.put("otherAvatarUrl", o.getAvatarUrl());
            m.put("otherRole", o.getRole());
        }
        LambdaQueryWrapper<Message> w = new LambdaQueryWrapper<>();
        w.eq(Message::getConversationId, c.getId())
                .eq(Message::getReceiverUserId, meUid)
                .eq(Message::getReadStatus, false);
        m.put("unread", messageMapper.selectCount(w));
        return m;
    }

    public Map<String, Object> toMessageVo(Message m) {
        Map<String, Object> r = new HashMap<>();
        r.put("id", m.getId());
        r.put("conversationId", m.getConversationId());
        r.put("senderUserId", m.getSenderUserId());
        r.put("receiverUserId", m.getReceiverUserId());
        r.put("messageType", m.getMessageType());
        r.put("content", m.getContent());
        r.put("cardRefId", m.getCardRefId());
        r.put("readStatus", m.getReadStatus());
        r.put("createdAt", m.getCreatedAt());
        return r;
    }

    private void broadcast(Conversation c, Map<String, Object> vo) {
        SimpMessagingTemplate template = messagingTemplateProvider.getIfAvailable();
        if (template == null) return;
        template.convertAndSend("/topic/conversations/" + c.getId(), vo);
        template.convertAndSend("/topic/users/" + c.getClientUserId() + "/conversations", toConversationVo(c, c.getClientUserId()));
        template.convertAndSend("/topic/users/" + c.getDeveloperUserId() + "/conversations", toConversationVo(c, c.getDeveloperUserId()));
    }
}
