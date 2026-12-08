package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.CompanyProfile;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.CompanyProfileMapper;
import com.college.recruitment.mapper.InterviewMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.OfferMapper;
import com.college.recruitment.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserMapper userMapper;
    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;
    private final OfferMapper offerMapper;
    private final CompanyProfileMapper companyProfileMapper;
    private final UserService userService;
    private final OperationLogService operationLogService;

    public AdminService(UserMapper userMapper, JobMapper jobMapper, ApplicationMapper applicationMapper,
                        InterviewMapper interviewMapper, OfferMapper offerMapper,
                        CompanyProfileMapper companyProfileMapper, UserService userService,
                        OperationLogService operationLogService) {
        this.userMapper = userMapper;
        this.jobMapper = jobMapper;
        this.applicationMapper = applicationMapper;
        this.interviewMapper = interviewMapper;
        this.offerMapper = offerMapper;
        this.companyProfileMapper = companyProfileMapper;
        this.userService = userService;
        this.operationLogService = operationLogService;
    }

    public Map<String, Object> stats() {
        Map<String, Object> s = new HashMap<>();
        s.put("enterprises", countUsers("enterprise"));
        s.put("students", countUsers("jobseeker"));
        s.put("jobs", jobMapper.selectCount(null));
        s.put("publishedJobs", jobMapper.selectCount(new LambdaQueryWrapper<Job>().eq(Job::getStatus, "published")));
        s.put("applications", applicationMapper.selectCount(null));
        s.put("hired", applicationMapper.selectCount(new LambdaQueryWrapper<Application>().eq(Application::getStatus, "hired")));
        s.put("interviews", interviewMapper.selectCount(null));
        s.put("pendingEnterprises", companyProfileMapper.selectCount(new LambdaQueryWrapper<CompanyProfile>()
                .eq(CompanyProfile::getVerified, "pending")));
        s.put("pendingJobs", jobMapper.selectCount(new LambdaQueryWrapper<Job>().eq(Job::getStatus, "pending")));
        return s;
    }

    public List<Map<String, Object>> enterprises() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "enterprise").orderByDesc(User::getCreatedAt))
                .stream().map(u -> {
                    Map<String, Object> m = userService.toVO(u);
                    m.put("applyCount", applicationMapper.selectCount(new LambdaQueryWrapper<Application>()
                            .eq(Application::getCompanyId, u.getId())));
                    return m;
                }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateEnterpriseStatus(Long id, String status) {
        User u = userMapper.selectById(id);
        if (u == null || !"enterprise".equals(u.getRole())) throw new BusinessException(404, "企业不存在");
        if (!List.of("approved", "rejected").contains(status)) throw new BusinessException(400, "非法状态");
        CompanyProfile c = userService.requireCompanyProfile(id);
        c.setVerified(status);
        c.setVerifiedAt(LocalDateTime.now());
        c.setVerifiedBy(UserContext.getUserId());
        if ("rejected".equals(status)) {
            c.setVerifyRemark("资质审核未通过");
        } else {
            c.setVerifyRemark(null);
        }
        companyProfileMapper.updateById(c);
        operationLogService.record("company", "audit", id, "企业认证：" + status);
    }

    public List<Map<String, Object>> students() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "jobseeker").orderByDesc(User::getCreatedAt))
                .stream().map(u -> {
                    Map<String, Object> m = userService.toVO(u);
                    m.put("applyCount", applicationMapper.selectCount(new LambdaQueryWrapper<Application>()
                            .eq(Application::getJobseekerId, u.getId())));
                    return m;
                }).toList();
    }

    public void updateStudentStatus(Long id, String status) {
        User u = userMapper.selectById(id);
        if (u == null || !"jobseeker".equals(u.getRole())) throw new BusinessException(404, "求职者不存在");
        if (!List.of("active", "disabled").contains(status)) throw new BusinessException(400, "非法状态");
        u.setStatus(status);
        userMapper.updateById(u);
    }

    public List<Job> jobs() {
        List<Job> jobs = jobMapper.selectList(new LambdaQueryWrapper<Job>().orderByDesc(Job::getCreatedAt));
        for (Job j : jobs) {
            j.setSalary(j.getSalaryText());
            j.setApplyCount(applicationMapper.selectCount(new LambdaQueryWrapper<Application>()
                    .eq(Application::getJobId, j.getId())));
        }
        return jobs;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateJobStatus(Long id, String status) {
        Job j = jobMapper.selectById(id);
        if (j == null) throw new BusinessException(404, "职位不存在");
        if (!List.of("published", "rejected", "unpublished").contains(status)) {
            throw new BusinessException(400, "非法状态");
        }
        j.setStatus(status);
        if ("published".equals(status) && j.getPublishedAt() == null) {
            j.setPublishedAt(LocalDateTime.now());
        }
        jobMapper.updateById(j);
        operationLogService.record("job", "audit", id, "职位审核：" + status);
    }

    private Long countUsers(String role) {
        return userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, role));
    }
}
