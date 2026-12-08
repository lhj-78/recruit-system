package com.college.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据字典。
 */
@Data
@TableName("dict")
public class Dict {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** industry/city/job_category/education/experience/scale */
    private String dictType;
    private String dictCode;
    private String dictLabel;
    private Integer sort;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
