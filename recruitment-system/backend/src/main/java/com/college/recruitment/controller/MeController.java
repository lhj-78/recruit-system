package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final UserService userService;

    public MeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<Map<String, Object>> me() {
        return Result.ok(userService.me());
    }

    @PutMapping("/profile")
    public Result<Map<String, Object>> profile(@RequestBody Map<String, Object> body) {
        return Result.ok(userService.updateProfile(body));
    }

    @PutMapping("/password")
    public Result<Void> password(@RequestBody Map<String, Object> body) {
        userService.updatePassword(str(body.get("oldPassword")), str(body.get("newPassword")));
        return Result.ok();
    }

    @PutMapping("/resume")
    public Result<Map<String, Object>> resume(@RequestBody Map<String, Object> body) {
        return Result.ok(userService.updateResume(body));
    }

    @PutMapping("/company")
    public Result<Map<String, Object>> company(@RequestBody Map<String, Object> body) {
        return Result.ok(userService.updateCompany(body));
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
