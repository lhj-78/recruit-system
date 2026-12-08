package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.ApplicationStatusLog;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.ApplicationStatusLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationStatusLogService {

    private final ApplicationStatusLogMapper logMapper;
    private final ApplicationMapper applicationMapper;

    public ApplicationStatusLogService(ApplicationStatusLogMapper logMapper, ApplicationMapper applicationMapper) {
        this.logMapper = logMapper;
        this.applicationMapper = applicationMapper;
    }

    public List<ApplicationStatusLog> listByApplication(Long applicationId) {
        Application app = applicationMapper.selectById(applicationId);
        if (app == null) throw new BusinessException(404, "投递记录不存在");
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        if ("enterprise".equals(role) && !app.getCompanyId().equals(userId)) {
            throw new BusinessException(403, "无权查看该投递日志");
        }
        if ("jobseeker".equals(role) && !app.getJobseekerId().equals(userId)) {
            throw new BusinessException(403, "无权查看该投递日志");
        }
        return logMapper.selectList(new LambdaQueryWrapper<ApplicationStatusLog>()
                .eq(ApplicationStatusLog::getApplicationId, applicationId)
                .orderByAsc(ApplicationStatusLog::getCreatedAt));
    }

    /** 记录一次状态流转（供业务层调用）。 */
    public void record(Long applicationId, String fromStatus, String toStatus, String remark) {
        ApplicationStatusLog log = new ApplicationStatusLog();
        log.setApplicationId(applicationId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(UserContext.getUserId());
        log.setOperatorRole(UserContext.getRole());
        log.setRemark(remark);
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }
}
