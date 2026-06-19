package com.aiplatform.review;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("client_stats")
public class ClientStats {
    @TableId
    private Long clientUserId;
    private Integer demandCount;
    private Integer completedOrderCount;
    private Integer cancelledOrderCount;
    private BigDecimal cancelRate;
    private Integer reviewCount;
    private BigDecimal rating;
    private OffsetDateTime updatedAt;
}
