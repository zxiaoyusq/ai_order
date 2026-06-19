package com.aiplatform.quote;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("quote")
public class Quote {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long demandId;
    private Long developerUserId;
    private Long clientUserId;
    private BigDecimal amount;
    private Integer deliveryDays;
    private String solution;
    private String deliverables;
    private String milestones;
    private String status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
