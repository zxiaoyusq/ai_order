package com.aiplatform.message;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long conversationId;
    private Long senderUserId;
    private Long receiverUserId;
    private String messageType;
    private String content;
    private Long cardRefId;
    private Boolean readStatus;
    private OffsetDateTime createdAt;
}
