package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Interview;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.Offer;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.InterviewMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.OfferMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;
    private final OfferMapper offerMapper;
    private final JobMapper jobMapper;
    private final ApplicationStatusLogService applicationStatusLogService;
    private final OperationLogService operationLogService;

    public StudentService(ApplicationMapper applicationMapper, InterviewMapper interviewMapper, OfferMapper offerMapper,
                          JobMapper jobMapper,
                          ApplicationStatusLogService applicationStatusLogService,
                          OperationLogService operationLogService) {
        this.applicationMapper = applicationMapper;
        this.interviewMapper = interviewMapper;
        this.offerMapper = offerMapper;
        this.jobMapper = jobMapper;
        this.applicationStatusLogService = applicationStatusLogService;
        this.operationLogService = operationLogService;
    }

    public List<Application> applications() {
        List<Application> apps = applicationMapper.selectList(new LambdaQueryWrapper<Application>()
                .eq(Application::getJobseekerId, UserContext.getUserId())
                .orderByDesc(Application::getCreatedAt));
        fillJobs(apps);
        return apps;
    }

    /** 回填职位薪资、地点、类别，便于求职者端卡片展示。 */
    public void fillJobs(List<Application> apps) {
        if (apps == null || apps.isEmpty()) return;
        Set<Long> jobIds = apps.stream().map(Application::getJobId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (jobIds.isEmpty()) return;
        Map<Long, Job> jobs = jobMapper.selectBatchIds(jobIds).stream()
                .collect(Collectors.toMap(Job::getId, Function.identity()));
        for (Application a : apps) {
            Job j = jobs.get(a.getJobId());
            if (j == null) continue;
            a.setSalary(j.getSalaryText());
            a.setLocation(j.getLocation());
            a.setCategory(j.getCategory());
        }
    }

    public List<Interview> interviews() {
        Map<Long, Application> apps = myApplicationMap();
        if (apps.isEmpty()) return Collections.emptyList();
        List<Interview> list = interviewMapper.selectList(new LambdaQueryWrapper<Interview>()
                .in(Interview::getApplicationId, apps.keySet())
                .orderByDesc(Interview::getCreatedAt));
        for (Interview iv : list) {
            Application app = apps.get(iv.getApplicationId());
            if (app != null) fill(iv, app);
        }
        return list;
    }

    public List<Offer> offers() {
        Map<Long, Application> apps = myApplicationMap();
        if (apps.isEmpty()) return Collections.emptyList();
        List<Offer> list = offerMapper.selectList(new LambdaQueryWrapper<Offer>()
                .in(Offer::getApplicationId, apps.keySet())
                .orderByDesc(Offer::getCreatedAt));
        for (Offer o : list) {
            Application app = apps.get(o.getApplicationId());
            if (app != null) fill(o, app);
        }
        return list;
    }

    public Interview confirmInterview(Long id, boolean confirm) {
        Interview iv = interviewMapper.selectById(id);
        Application app = iv == null ? null : applicationMapper.selectById(iv.getApplicationId());
        if (app == null || !app.getJobseekerId().equals(UserContext.getUserId())) {
            throw new BusinessException(404, "面试不存在");
        }
        iv.setStatus(confirm ? "confirmed" : "declined");
        interviewMapper.updateById(iv);
        fill(iv, app);
        return iv;
    }

    @Transactional(rollbackFor = Exception.class)
    public Offer acceptOffer(Long id, boolean accept) {
        Offer o = offerMapper.selectById(id);
        Application app = o == null ? null : applicationMapper.selectById(o.getApplicationId());
        if (app == null || !app.getJobseekerId().equals(UserContext.getUserId())) {
            throw new BusinessException(404, "Offer 不存在");
        }
        o.setStatus(accept ? "accepted" : "declined");
        o.setRespondAt(LocalDateTime.now());
        offerMapper.updateById(o);
        if (accept) {
            String fromStatus = app.getStatus();
            app.setStatus("hired");
            applicationMapper.updateById(app);
            applicationStatusLogService.record(app.getId(), fromStatus, "hired", "求职者接受 Offer");
            operationLogService.record("application", "update", app.getId(), "接受 Offer");
        }
        fill(o, app);
        return o;
    }

    private Map<Long, Application> myApplicationMap() {
        List<Application> apps = applicationMapper.selectList(new LambdaQueryWrapper<Application>()
                .eq(Application::getJobseekerId, UserContext.getUserId()));
        return apps.stream().collect(Collectors.toMap(Application::getId, Function.identity()));
    }

    private void fill(Interview iv, Application app) {
        iv.setJobTitle(app.getJobTitle());
        iv.setStudentName(app.getJobseekerName());
        iv.setCompanyName(app.getCompanyName());
    }

    private void fill(Offer o, Application app) {
        o.setJobTitle(app.getJobTitle());
        o.setStudentName(app.getJobseekerName());
        o.setCompanyName(app.getCompanyName());
    }
}
