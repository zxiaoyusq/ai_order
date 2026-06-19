package com.aiplatform.payment;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("withdraw_request")
public class WithdrawRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String accountInfo;
    private String status;
    private String auditNote;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
