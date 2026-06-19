package com.aiplatform.servicepackage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("service_package")
public class ServicePackage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long developerUserId;
    private String title;
    private String category;
    private String description;
    private String deliverables;
    private String exclusions;
    private BigDecimal price;
    private Integer deliveryDays;
    private String afterSales;
    private String status;
    private String auditStatus;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
