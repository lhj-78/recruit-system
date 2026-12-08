package com.college.recruitment.service;

import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.JobseekerProfile;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.CompanyProfileMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.UserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JobServiceLogTest {

    @Mock private JobMapper jobMapper;
    @Mock private ApplicationMapper applicationMapper;
    @Mock private UserMapper userMapper;
    @Mock private CompanyProfileMapper companyProfileMapper;
    @Mock private UserService userService;
    @Mock private ResumeService resumeService;
    @Mock private ApplicationStatusLogService applicationStatusLogService;
    @Mock private OperationLogService operationLogService;

    @InjectMocks private JobService jobService;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("投递成功后写入状态流转日志与操作日志")
    void apply_shouldRecordLogs() {
        User jobseeker = new User();
        jobseeker.setId(2L);
        jobseeker.setName("张三");
        jobseeker.setRole("jobseeker");
        when(userMapper.selectById(2L)).thenReturn(jobseeker);

        Job job = new Job();
        job.setId(10L);
        job.setTitle("Java 后端开发工程师");
        job.setCompanyId(3L);
        job.setCompanyName("星辰科技");
        job.setStatus("published");
        when(jobMapper.selectById(10L)).thenReturn(job);

        when(applicationMapper.selectCount(any())).thenReturn(0L);
        JobseekerProfile profile = new JobseekerProfile();
        profile.setUserId(2L);
        profile.setMajor("计算机科学与技术");
        when(userService.requireJobseekerProfile(2L)).thenReturn(profile);
        when(userService.resumeSnapshot(2L)).thenReturn("{}");
        when(applicationMapper.insert(any(Application.class))).thenAnswer(invocation -> {
            Application a = invocation.getArgument(0);
            a.setId(99L);
            return 1;
        });

        UserContext.set(2L, "jobseeker");
        Application result = jobService.apply(10L, null);

        assertEquals("pending", result.getStatus());
        assertEquals("星辰科技", result.getCompanyName());

        ArgumentCaptor<String> fromStatus = ArgumentCaptor.forClass(String.class);
        verify(applicationStatusLogService).record(eq(99L), fromStatus.capture(), eq("pending"), contains("Java"));
        assertNull(fromStatus.getValue());
        verify(operationLogService).record(eq("application"), eq("create"), eq(99L), contains("Java"));
    }
}
