package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Interview;
import com.college.recruitment.service.StudentService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final StudentService studentService;

    public InterviewController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/{id}/confirm")
    public Result<Interview> confirm(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(studentService.confirmInterview(id, Boolean.TRUE.equals(body.get("confirm"))));
    }
}
