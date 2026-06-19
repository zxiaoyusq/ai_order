package com.aiplatform.ops;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("audit_log")
public class AuditLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long actorUserId;
    private String actorRole;
    private String action;
    private String targetType;
    private Long targetId;
    private String beforeData;
    private String afterData;
    private String ipAddress;
    private String userAgent;
    private OffsetDateTime createdAt;
}
