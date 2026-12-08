package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("application")
public class Application {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long jobId;
    private String jobTitle;
    private Long companyId;
    private String companyName;
    private Long jobseekerId;
    private String jobseekerName;
    private String jobseekerMajor;
    private String resumeSnapshot;
    private String status;
    private String rejectReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime viewedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    // ---- 展示用职位快照（来自 job 表，非数据库字段） ----
    @TableField(exist = false)
    private String salary;
    @TableField(exist = false)
    private String location;
    @TableField(exist = false)
    private String category;
}
