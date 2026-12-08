package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 简历表，一名求职者可维护多份简历。
 */
@Data
@TableName("resume")
public class Resume {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long jobseekerId;
    private String name;

    /** 1 公开 / 0 私有 */
    private Integer publicFlag;

    /** 1 默认 / 0 否 */
    private Integer defaultFlag;

    private String realName;
    private String gender;
    private String phone;
    private String email;
    private String currentCity;
    private String educationLevel;
    private String school;
    private String major;
    private String graduationYear;
    private Integer workYears;

    private String intentionJob;
    private String intentionCity;
    private String intentionSalary;

    private String educationJson;
    private String workExperiencesJson;
    private String projectsJson;

    private String skills;
    private String selfEvaluation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
