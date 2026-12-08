package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Offer;
import com.college.recruitment.service.StudentService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final StudentService studentService;

    public OfferController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/{id}/accept")
    public Result<Offer> accept(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(studentService.acceptOffer(id, Boolean.TRUE.equals(body.get("accept"))));
    }
}
