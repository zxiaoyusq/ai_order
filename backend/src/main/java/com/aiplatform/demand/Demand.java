package com.aiplatform.demand;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("demand")
public class Demand {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long clientUserId;
    private String title;
    private String category;
    private String description;
    private String skills;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private Integer expectedDeliveryDays;
    private Boolean remote;
    private String status;
    private String auditStatus;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
