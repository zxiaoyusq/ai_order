package com.aiplatform.developer;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("developer_profile")
public class DeveloperProfile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String bio;
    private String skills;
    private String serviceCategories;
    private Integer yearsOfExperience;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String availableStatus;
    private String location;
    private BigDecimal rating;
    private String caseDescription;
    private String auditStatus;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
