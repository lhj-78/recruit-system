package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 求职者在线简历表，主键即用户 ID。
 */
@Data
@TableName("jobseeker_profile")
public class JobseekerProfile {
    @TableId(value = "user_id", type = IdType.INPUT)
    private Long userId;

    private String realName;
    private String gender;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    private String phone;
    private String email;
    private String currentCity;
    private String educationLevel;
    private String school;
    private String major;
    private String graduationYear;
    private Integer workYears;
    private String currentStatus;
    private String intentionJob;
    private String intentionCity;
    private String intentionSalary;
    private String educationJson;
    private String workExperiencesJson;
    private String projectsJson;
    private String skills;
    private String selfEvaluation;
    private Integer completionRate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
