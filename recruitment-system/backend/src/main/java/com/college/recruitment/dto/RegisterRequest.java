package com.college.recruitment.dto;

import lombok.Data;

/**
 * 用户账号注册请求，仅包含 user 表字段。
 */
@Data
public class RegisterRequest {
    private String role;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
}
