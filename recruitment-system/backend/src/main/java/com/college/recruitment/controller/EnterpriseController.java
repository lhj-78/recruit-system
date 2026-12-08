package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Interview;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.Offer;
import com.college.recruitment.service.EnterpriseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enterprise")
public class EnterpriseController {

    private final EnterpriseService enterpriseService;

    public EnterpriseController(EnterpriseService enterpriseService) {
        this.enterpriseService = enterpriseService;
    }

    @GetMapping("/jobs")
    public Result<List<Job>> jobs() {
        return Result.ok(enterpriseService.myJobs());
    }

    @GetMapping("/applications")
    public Result<List<Application>> applications() {
        return Result.ok(enterpriseService.myApplications());
    }

    @GetMapping("/students/{id}/resume")
    public Result<Map<String, Object>> studentResume(@PathVariable Long id) {
        return Result.ok(enterpriseService.viewStudentResume(id));
    }

    @PutMapping("/applications/{id}/status")
    public Result<Application> applicationStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(enterpriseService.updateApplicationStatus(id, str(body.get("status"))));
    }

    @PostMapping("/interviews")
    public Result<Interview> scheduleInterview(@RequestBody Map<String, Object> body) {
        return Result.ok(enterpriseService.scheduleInterview(body));
    }

    @GetMapping("/interviews")
    public Result<List<Interview>> interviews() {
        return Result.ok(enterpriseService.myInterviews());
    }

    @PostMapping("/offers")
    public Result<Offer> sendOffer(@RequestBody Map<String, Object> body) {
        return Result.ok(enterpriseService.sendOffer(body));
    }

    @GetMapping("/offers")
    public Result<List<Offer>> offers() {
        return Result.ok(enterpriseService.myOffers());
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
