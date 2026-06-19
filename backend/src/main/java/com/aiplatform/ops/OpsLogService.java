package com.aiplatform.ops;

import com.aiplatform.ops.mapper.AuditLogMapper;
import com.aiplatform.ops.mapper.EventTrackingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class OpsLogService {

    private final AuditLogMapper auditLogMapper;
    private final EventTrackingMapper eventTrackingMapper;

    public void audit(Long actorUserId, String actorRole, String action, String targetType, Long targetId) {
        AuditLog log = new AuditLog();
        log.setActorUserId(actorUserId);
        log.setActorRole(actorRole);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setCreatedAt(OffsetDateTime.now());
        auditLogMapper.insert(log);
    }

    public void event(Long userId, String eventType, String targetType, Long targetId) {
        EventTracking event = new EventTracking();
        event.setUserId(userId);
        event.setEventType(eventType);
        event.setTargetType(targetType);
        event.setTargetId(targetId);
        event.setCreatedAt(OffsetDateTime.now());
        eventTrackingMapper.insert(event);
    }
}
