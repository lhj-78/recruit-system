package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 企业档案表，主键即用户 ID。
 */
@Data
@TableName("company_profile")
public class CompanyProfile {
    @TableId(value = "user_id", type = IdType.INPUT)
    private Long userId;

    private String companyName;
    private String creditCode;
    private String industry;
    @TableField("`scale`")
    private String scale;
    private String address;
    private String contact;
    private String contactPhone;
    private String intro;
    private String verified;
    private String verifyRemark;
    private LocalDateTime verifiedAt;
    private Long verifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
