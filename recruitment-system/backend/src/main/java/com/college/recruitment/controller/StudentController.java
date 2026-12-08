package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Interview;
import com.college.recruitment.entity.Offer;
import com.college.recruitment.service.StudentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/applications")
    public Result<List<Application>> applications() {
        return Result.ok(studentService.applications());
    }

    @GetMapping("/interviews")
    public Result<List<Interview>> interviews() {
        return Result.ok(studentService.interviews());
    }

    @GetMapping("/offers")
    public Result<List<Offer>> offers() {
        return Result.ok(studentService.offers());
    }
}
