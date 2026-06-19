package com.aiplatform.review;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long reviewerUserId;
    private Long revieweeUserId;
    private String reviewerRole;
    private Integer rating;
    private String content;
    private Boolean visible;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
