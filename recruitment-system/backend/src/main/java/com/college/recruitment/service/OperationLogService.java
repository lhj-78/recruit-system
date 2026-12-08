package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.OperationLog;
import com.college.recruitment.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogService(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    public List<OperationLog> list(String module, String action, Integer limit) {
        LambdaQueryWrapper<OperationLog> qw = new LambdaQueryWrapper<>();
        if (module != null && !module.isBlank()) qw.eq(OperationLog::getModule, module);
        if (action != null && !action.isBlank()) qw.eq(OperationLog::getAction, action);
        qw.orderByDesc(OperationLog::getCreatedAt);
        int size = limit == null || limit <= 0 ? 100 : Math.min(limit, 500);
        qw.last("LIMIT " + size);
        return operationLogMapper.selectList(qw);
    }

    /** 记录一条操作日志（供业务层调用）。 */
    public void record(String module, String action, Long targetId, String detail) {
        OperationLog log = new OperationLog();
        log.setOperatorId(UserContext.getUserId());
        log.setOperatorRole(UserContext.getRole());
        log.setModule(module);
        log.setAction(action);
        log.setTargetId(targetId);
        log.setDetail(detail);
        log.setCreatedAt(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}
