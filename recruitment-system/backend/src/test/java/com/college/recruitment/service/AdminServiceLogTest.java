package com.college.recruitment.service;

import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.CompanyProfile;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.CompanyProfileMapper;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminServiceLogTest {

    @Mock private UserMapper userMapper;
    @Mock private JobMapper jobMapper;
    @Mock private ApplicationMapper applicationMapper;
    @Mock private InterviewMapper interviewMapper;
    @Mock private OfferMapper offerMapper;
    @Mock private CompanyProfileMapper companyProfileMapper;
    @Mock private UserService userService;
    @Mock private OperationLogService operationLogService;

    @InjectMocks private AdminService adminService;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("管理员审核企业认证时记录操作日志")
    void updateEnterpriseStatus_shouldRecordLog() {
        User enterprise = new User();
        enterprise.setId(3L);
        enterprise.setRole("enterprise");
        when(userMapper.selectById(3L)).thenReturn(enterprise);

        CompanyProfile company = new CompanyProfile();
        company.setUserId(3L);
        company.setCompanyName("星辰科技");
        company.setVerified("pending");
        when(userService.requireCompanyProfile(3L)).thenReturn(company);
        when(companyProfileMapper.updateById(company)).thenReturn(1);

        UserContext.set(1L, "admin");
        adminService.updateEnterpriseStatus(3L, "approved");

        assertEquals("approved", company.getVerified());
        assertEquals(1L, company.getVerifiedBy());
        assertNotNull(company.getVerifiedAt());
        verify(operationLogService).record(eq("company"), eq("audit"), eq(3L), contains("approved"));
    }

    @Test
    @DisplayName("管理员审核职位时记录操作日志并填写发布时间")
    void updateJobStatus_shouldRecordLog() {
        Job job = new Job();
        job.setId(10L);
        job.setTitle("Java 工程师");
        job.setStatus("pending");
        when(jobMapper.selectById(10L)).thenReturn(job);
        when(jobMapper.updateById(job)).thenReturn(1);

        UserContext.set(1L, "admin");
        adminService.updateJobStatus(10L, "published");

        assertEquals("published", job.getStatus());
        assertNotNull(job.getPublishedAt());
        verify(operationLogService).record(eq("job"), eq("audit"), eq(10L), contains("published"));
    }
}
