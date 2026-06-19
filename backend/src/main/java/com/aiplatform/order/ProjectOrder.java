package com.aiplatform.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("project_order")
public class ProjectOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long demandId;
    private Long quoteId;
    private Long clientUserId;
    private Long developerUserId;
    private BigDecimal amount;
    private String deliveryNote;
    private String status;
    private OffsetDateTime paidAt;
    private OffsetDateTime completedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
