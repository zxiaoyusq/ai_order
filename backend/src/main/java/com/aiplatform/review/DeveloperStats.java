package com.aiplatform.review;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("developer_stats")
public class DeveloperStats {
    @TableId
    private Long developerUserId;
    private BigDecimal rating;
    private Integer reviewCount;
    private Integer dealCount;
    private Integer completedOrderCount;
    private Integer cancelledOrderCount;
    private BigDecimal completionRate;
    private BigDecimal positiveRate;
    private OffsetDateTime updatedAt;
}
