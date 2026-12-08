package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job")
public class Job {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long companyId;
    private String companyName;
    private String title;
    private String category;
    private Integer salaryMin;
    private Integer salaryMax;
    private String salaryText;
    private String location;
    private String education;
    private String experience;
    private Integer headcount;
    private String responsibilities;
    private String requirements;
    private String status;
    private String rejectReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    /** 薪资展示文本（兼容前端字段，非数据库字段） */
    @TableField(exist = false)
    private String salary;

    /** 投递人数（非数据库字段，查询时填充） */
    @TableField(exist = false)
    private Long applyCount;
}
