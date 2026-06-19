package com.aiplatform.milestone;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("project_milestone")
public class ProjectMilestone {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String title;
    private String description;
    private BigDecimal amount;
    private Integer sortOrder;
    private String status;
    private String deliveryNote;
    private OffsetDateTime submittedAt;
    private OffsetDateTime acceptedAt;
    private OffsetDateTime rejectedAt;
    private String rejectReason;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
