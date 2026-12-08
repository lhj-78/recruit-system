package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Job;
import com.college.recruitment.service.JobService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(required = false) String query,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(required = false) String salary,
                                            @RequestParam(required = false) String location,
                                            @RequestParam(required = false) String education,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(jobService.listPublic(query, category, salary, location, education, page, size));
    }

    @GetMapping("/{id}")
    public Result<Job> detail(@PathVariable Long id) {
        return Result.ok(jobService.detail(id));
    }

    @PostMapping
    public Result<Job> create(@RequestBody Map<String, Object> body) {
        return Result.ok(jobService.create(body));
    }

    @PutMapping("/{id}")
    public Result<Job> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(jobService.update(id, body));
    }

    @PutMapping("/{id}/status")
    public Result<Job> status(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(jobService.updateStatus(id, str(body.get("status"))));
    }

    @PostMapping("/{id}/apply")
    public Result<Application> apply(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        Long resumeId = null;
        if (body != null && body.get("resumeId") != null) {
            resumeId = Long.valueOf(String.valueOf(body.get("resumeId")));
        }
        return Result.ok(jobService.apply(id, resumeId));
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
