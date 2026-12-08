package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview")
public class Interview {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applicationId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interviewTime;

    /** online / offline */
    @TableField("`type`")
    private String type;
    private String address;
    @TableField("`round`")
    private String round;
    private String interviewer;
    private String status;
    private String feedback;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // ---- 展示用冗余字段（来自投递记录） ----
    @TableField(exist = false)
    private String jobTitle;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String companyName;
}
