package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.OperationLog;
import com.college.recruitment.service.OperationLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/operation-logs")
public class OperationLogController {

    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @GetMapping
    public Result<List<OperationLog>> list(@RequestParam(required = false) String module,
                                           @RequestParam(required = false) String action,
                                           @RequestParam(required = false) Integer limit) {
        return Result.ok(operationLogService.list(module, action, limit));
    }
}
