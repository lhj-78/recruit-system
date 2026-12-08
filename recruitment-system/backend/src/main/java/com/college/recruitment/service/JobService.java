package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.CompanyProfile;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.Resume;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.CompanyProfileMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JobService {

    private static final Pattern SALARY_PATTERN =
            Pattern.compile("(\\d+)\\s*[-~至]\\s*(\\d+)\\s*([Kk千]?)");

    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;
    private final UserMapper userMapper;
    private final CompanyProfileMapper companyProfileMapper;
    private final UserService userService;
    private final ResumeService resumeService;
    private final ApplicationStatusLogService applicationStatusLogService;
    private final OperationLogService operationLogService;

    public JobService(JobMapper jobMapper, ApplicationMapper applicationMapper, UserMapper userMapper,
                      CompanyProfileMapper companyProfileMapper, UserService userService,
                      ResumeService resumeService,
                      ApplicationStatusLogService applicationStatusLogService,
                      OperationLogService operationLogService) {
        this.jobMapper = jobMapper;
        this.applicationMapper = applicationMapper;
        this.userMapper = userMapper;
        this.companyProfileMapper = companyProfileMapper;
        this.userService = userService;
        this.resumeService = resumeService;
        this.applicationStatusLogService = applicationStatusLogService;
        this.operationLogService = operationLogService;
    }

    public Map<String, Object> listPublic(String query, String category, String salary, String location,
                                          String education, long page, long size) {
        LambdaQueryWrapper<Job> qw = new LambdaQueryWrapper<>();
        qw.eq(Job::getStatus, "published");
        if (query != null && !query.isBlank()) {
            qw.and(w -> w.like(Job::getTitle, query)
                    .or().like(Job::getCompanyName, query)
                    .or().like(Job::getCategory, query)
                    .or().like(Job::getRequirements, query));
        }
        if (category != null && !category.isBlank()) qw.eq(Job::getCategory, category);
        if (salary != null && !salary.isBlank()) qw.eq(Job::getSalaryText, salary);
        if (location != null && !location.isBlank()) qw.eq(Job::getLocation, location);
        if (education != null && !education.isBlank()) qw.eq(Job::getEducation, education);
        qw.orderByDesc(Job::getCreatedAt);

        Page<Job> result = jobMapper.selectPage(new Page<>(page, size), qw);
        result.getRecords().forEach(this::fillSalary);

        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("current", result.getCurrent());
        map.put("size", result.getSize());
        return map;
    }

    public Job detail(Long id) {
        Job j = jobMapper.selectById(id);
        if (j == null) throw new BusinessException(404, "职位不存在");
        fillSalary(j);
        return j;
    }

    @Transactional(rollbackFor = Exception.class)
    public Job create(Map<String, Object> body) {
        User u = currentUser();
        if (!"enterprise".equals(u.getRole())) throw new BusinessException(403, "仅企业可发布职位");
        CompanyProfile company = companyProfileMapper.selectById(u.getId());
        if (company == null || !"approved".equals(company.getVerified())) {
            throw new BusinessException(403, "企业尚未通过认证，无法发布职位");
        }
        String title = str(body.get("title"));
        if (title == null || title.isBlank()) throw new BusinessException(400, "职位标题不能为空");
        Job j = new Job();
        j.setCompanyId(u.getId());
        j.setCompanyName(company.getCompanyName());
        j.setTitle(title);
        j.setCategory(str(body.get("category")));
        applySalary(j, str(body.get("salary")));
        j.setLocation(str(body.get("location")));
        j.setEducation(str(body.get("education")));
        j.setExperience(str(body.get("experience")));
        j.setHeadcount(body.get("headcount") != null ? Integer.parseInt(String.valueOf(body.get("headcount"))) : 1);
        j.setResponsibilities(str(body.get("responsibilities")));
        j.setRequirements(str(body.get("requirements")));
        String status = str(body.get("status"));
        j.setStatus("draft".equals(status) ? "draft" : "pending");
        j.setCreatedAt(LocalDateTime.now());
        jobMapper.insert(j);
        operationLogService.record("job", "create", j.getId(), j.getTitle());
        fillSalary(j);
        return j;
    }

    @Transactional(rollbackFor = Exception.class)
    public Job update(Long id, Map<String, Object> body) {
        User u = currentUser();
        Job j = jobMapper.selectById(id);
        if (j == null || !j.getCompanyId().equals(u.getId())) throw new BusinessException(404, "职位不存在");
        if (body.get("title") != null) j.setTitle(str(body.get("title")));
        if (body.get("category") != null) j.setCategory(str(body.get("category")));
        if (body.get("salary") != null) applySalary(j, str(body.get("salary")));
        if (body.get("location") != null) j.setLocation(str(body.get("location")));
        if (body.get("education") != null) j.setEducation(str(body.get("education")));
        if (body.get("experience") != null) j.setExperience(str(body.get("experience")));
        if (body.get("headcount") != null) j.setHeadcount(Integer.parseInt(String.valueOf(body.get("headcount"))));
        if (body.get("responsibilities") != null) j.setResponsibilities(str(body.get("responsibilities")));
        if (body.get("requirements") != null) j.setRequirements(str(body.get("requirements")));
        jobMapper.updateById(j);
        operationLogService.record("job", "update", j.getId(), j.getTitle());
        fillSalary(j);
        return j;
    }

    @Transactional(rollbackFor = Exception.class)
    public Job updateStatus(Long id, String status) {
        User u = currentUser();
        Job j = jobMapper.selectById(id);
        if (j == null || !j.getCompanyId().equals(u.getId())) throw new BusinessException(404, "职位不存在");
        if (!List.of("draft", "pending", "unpublished").contains(status)) {
            throw new BusinessException(400, "非法状态");
        }
        j.setStatus(status);
        jobMapper.updateById(j);
        operationLogService.record("job", "update", j.getId(), "提交状态：" + status);
        fillSalary(j);
        return j;
    }

    @Transactional(rollbackFor = Exception.class)
    public Application apply(Long jobId, Long resumeId) {
        User u = currentUser();
        if (!"jobseeker".equals(u.getRole())) throw new BusinessException(403, "仅求职者可投递");
        Job j = jobMapper.selectById(jobId);
        if (j == null || !"published".equals(j.getStatus())) {
            throw new BusinessException(404, "职位不存在或未开放投递");
        }
        Long existed = applicationMapper.selectCount(new LambdaQueryWrapper<Application>()
                .eq(Application::getJobId, jobId)
                .eq(Application::getJobseekerId, u.getId()));
        if (existed > 0) throw new BusinessException(409, "您已投递过该职位");

        Application a = new Application();
        a.setJobId(j.getId());
        a.setJobTitle(j.getTitle());
        a.setCompanyId(j.getCompanyId());
        a.setCompanyName(j.getCompanyName());
        a.setJobseekerId(u.getId());
        a.setJobseekerName(u.getName());
        a.setJobseekerMajor(userService.requireJobseekerProfile(u.getId()).getMajor());
        a.setResumeSnapshot(userService.resumeSnapshot(u.getId()));

        if (resumeId != null) {
            Resume r = resumeService.requireOwnResume(resumeId);
            if (r.getRealName() != null && !r.getRealName().isBlank()) a.setJobseekerName(r.getRealName());
            if (r.getMajor() != null && !r.getMajor().isBlank()) a.setJobseekerMajor(r.getMajor());
            a.setResumeSnapshot(resumeService.toSnapshotJson(r));
        }

        a.setStatus("pending");
        a.setCreatedAt(LocalDateTime.now());
        applicationMapper.insert(a);
        applicationStatusLogService.record(a.getId(), null, "pending", "投递职位：" + j.getTitle());
        operationLogService.record("application", "create", a.getId(), "投递职位：" + j.getTitle());
        return a;
    }

    private User currentUser() {
        User u = userMapper.selectById(UserContext.getUserId());
        if (u == null) throw new BusinessException(401, "用户不存在");
        return u;
    }

    private void fillSalary(Job j) {
        j.setSalary(j.getSalaryText());
    }

    private void applySalary(Job j, String salaryText) {
        j.setSalaryText(salaryText);
        j.setSalaryMin(null);
        j.setSalaryMax(null);
        if (salaryText == null) return;
        Matcher m = SALARY_PATTERN.matcher(salaryText);
        if (m.find()) {
            int factor = m.group(3) != null && !m.group(3).isEmpty() ? 1000 : 1;
            j.setSalaryMin(Integer.parseInt(m.group(1)) * factor);
            j.setSalaryMax(Integer.parseInt(m.group(2)) * factor);
        }
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
