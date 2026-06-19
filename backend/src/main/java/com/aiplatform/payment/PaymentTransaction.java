package com.aiplatform.payment;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("payment_transaction")
public class PaymentTransaction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long paymentOrderId;
    private Long orderId;
    private String transactionNo;
    private String channel;
    private BigDecimal amount;
    private String status;
    private String rawPayload;
    private OffsetDateTime createdAt;
}
