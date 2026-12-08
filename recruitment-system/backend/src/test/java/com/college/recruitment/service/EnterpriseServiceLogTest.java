package com.college.recruitment.service;

import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.InterviewMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.OfferMapper;
import com.college.recruitment.mapper.UserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EnterpriseServiceLogTest {

    @Mock private JobMapper jobMapper;
    @Mock private ApplicationMapper applicationMapper;
    @Mock private InterviewMapper interviewMapper;
    @Mock private OfferMapper offerMapper;
    @Mock private UserMapper userMapper;
    @Mock private UserService userService;
    @Mock private ApplicationStatusLogService applicationStatusLogService;
    @Mock private OperationLogService operationLogService;

    @InjectMocks private EnterpriseService enterpriseService;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("企业更新投递状态时记录状态流转与操作日志")
    void updateApplicationStatus_shouldRecordLogs() {
        Application app = application(5L, 3L, "pending");
        when(applicationMapper.selectById(5L)).thenReturn(app);

        UserContext.set(3L, "enterprise");
        enterpriseService.updateApplicationStatus(5L, "shortlisted");

        verify(applicationStatusLogService).record(eq(5L), eq("pending"), eq("shortlisted"), isNull());
        verify(operationLogService).record(eq("application"), eq("update"), eq(5L), contains("pending -> shortlisted"));
        assertEquals("shortlisted", app.getStatus());
    }

    @Test
    @DisplayName("安排面试时投递状态流转到 interview 并记录日志")
    void scheduleInterview_shouldRecordLogs() {
        User company = new User();
        company.setId(3L);
        company.setRole("enterprise");
        when(userMapper.selectById(3L)).thenReturn(company);

        Application app = application(5L, 3L, "shortlisted");
        when(applicationMapper.selectById(5L)).thenReturn(app);

        Map<String, Object> body = new HashMap<>();
        body.put("applicationId", 5L);
        body.put("time", "2026-12-10 10:00:00");
        body.put("type", "线上");
        body.put("address", "线上会议");
        body.put("round", "第一轮");

        UserContext.set(3L, "enterprise");
        enterpriseService.scheduleInterview(body);

        verify(applicationStatusLogService).record(eq(5L), eq("shortlisted"), eq("interview"), eq("安排面试"));
        verify(operationLogService).record(eq("application"), eq("update"), eq(5L), contains("安排面试"));
        assertEquals("interview", app.getStatus());
    }

    @Test
    @DisplayName("发放 Offer 时记录操作日志")
    void sendOffer_shouldRecordLog() {
        User company = new User();
        company.setId(3L);
        company.setRole("enterprise");
        when(userMapper.selectById(3L)).thenReturn(company);

        Application app = application(5L, 3L, "interview");
        when(applicationMapper.selectById(5L)).thenReturn(app);

        Map<String, Object> body = new HashMap<>();
        body.put("applicationId", 5L);
        body.put("salary", "12K");
        body.put("description", "欢迎加入");

        UserContext.set(3L, "enterprise");
        enterpriseService.sendOffer(body);

        verify(operationLogService).record(eq("application"), eq("update"), eq(5L), contains("Offer"));
    }

    private Application application(Long id, Long companyId, String status) {
        Application app = new Application();
        app.setId(id);
        app.setCompanyId(companyId);
        app.setJobseekerId(2L);
        app.setJobseekerName("张三");
        app.setJobTitle("Java 工程师");
        app.setCompanyName("星辰科技");
        app.setStatus(status);
        return app;
    }
}
