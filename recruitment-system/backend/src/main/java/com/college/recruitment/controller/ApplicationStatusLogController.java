package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.ApplicationStatusLog;
import com.college.recruitment.service.ApplicationStatusLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationStatusLogController {

    private final ApplicationStatusLogService applicationStatusLogService;

    public ApplicationStatusLogController(ApplicationStatusLogService applicationStatusLogService) {
        this.applicationStatusLogService = applicationStatusLogService;
    }

    @GetMapping("/{applicationId}/status-logs")
    public Result<List<ApplicationStatusLog>> list(@PathVariable Long applicationId) {
        return Result.ok(applicationStatusLogService.listByApplication(applicationId));
    }
}
