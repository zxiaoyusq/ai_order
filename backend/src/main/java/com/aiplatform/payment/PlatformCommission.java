package com.aiplatform.payment;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("platform_commission")
public class PlatformCommission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long paymentOrderId;
    private Long developerUserId;
    private BigDecimal orderAmount;
    private BigDecimal commissionRate;
    private BigDecimal commissionAmount;
    private BigDecimal developerSettlementAmount;
    private String status;
    private OffsetDateTime createdAt;
    private OffsetDateTime settledAt;
}
