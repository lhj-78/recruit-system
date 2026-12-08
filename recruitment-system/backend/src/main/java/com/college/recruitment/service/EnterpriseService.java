package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Interview;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.Offer;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.InterviewMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.OfferMapper;
import com.college.recruitment.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EnterpriseService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;
    private final OfferMapper offerMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final ApplicationStatusLogService applicationStatusLogService;
    private final OperationLogService operationLogService;

    public EnterpriseService(JobMapper jobMapper, ApplicationMapper applicationMapper,
                             InterviewMapper interviewMapper, OfferMapper offerMapper,
                             UserMapper userMapper, UserService userService,
                             ApplicationStatusLogService applicationStatusLogService,
                             OperationLogService operationLogService) {
        this.jobMapper = jobMapper;
        this.applicationMapper = applicationMapper;
        this.interviewMapper = interviewMapper;
        this.offerMapper = offerMapper;
        this.userMapper = userMapper;
        this.userService = userService;
        this.applicationStatusLogService = applicationStatusLogService;
        this.operationLogService = operationLogService;
    }

    public Map<String, Object> viewStudentResume(Long jobseekerId) {
        User u = userMapper.selectById(jobseekerId);
        if (u == null || !"jobseeker".equals(u.getRole())) {
            throw new BusinessException(404, "求职者不存在");
        }
        return userService.toVO(u);
    }

    public List<Job> myJobs() {
        List<Job> jobs = jobMapper.selectList(new LambdaQueryWrapper<Job>()
                .eq(Job::getCompanyId, UserContext.getUserId())
                .orderByDesc(Job::getCreatedAt));
        for (Job j : jobs) {
            j.setSalary(j.getSalaryText());
            j.setApplyCount(applicationMapper.selectCount(new LambdaQueryWrapper<Application>()
                    .eq(Application::getJobId, j.getId())));
        }
        return jobs;
    }

    public List<Application> myApplications() {
        List<Application> apps = applicationMapper.selectList(new LambdaQueryWrapper<Application>()
                .eq(Application::getCompanyId, UserContext.getUserId())
                .orderByDesc(Application::getCreatedAt));
        if (!apps.isEmpty()) {
            Set<Long> jobIds = apps.stream().map(Application::getJobId)
                    .filter(Objects::nonNull).collect(Collectors.toSet());
            if (!jobIds.isEmpty()) {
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
        }
        return apps;
    }

    @Transactional(rollbackFor = Exception.class)
    public Application updateApplicationStatus(Long id, String status) {
        Application app = applicationMapper.selectById(id);
        if (app == null || !app.getCompanyId().equals(UserContext.getUserId())) {
            throw new BusinessException(404, "投递记录不存在");
        }
        if (!List.of("viewed", "shortlisted", "interview", "rejected", "hired").contains(status)) {
            throw new BusinessException(400, "非法状态");
        }
        String fromStatus = app.getStatus();
        app.setStatus(status);
        if ("viewed".equals(status) && app.getViewedAt() == null) {
            app.setViewedAt(LocalDateTime.now());
        }
        applicationMapper.updateById(app);
        applicationStatusLogService.record(app.getId(), fromStatus, status, null);
        operationLogService.record("application", "update", app.getId(), "状态 " + fromStatus + " -> " + status);
        return app;
    }

    @Transactional(rollbackFor = Exception.class)
    public Interview scheduleInterview(Map<String, Object> body) {
        User u = currentUser();
        Long applicationId = parseLong(body.get("applicationId"));
        Application app = applicationMapper.selectById(applicationId);
        if (app == null || !app.getCompanyId().equals(u.getId())) {
            throw new BusinessException(404, "投递记录不存在");
        }
        Interview iv = new Interview();
        iv.setApplicationId(app.getId());
        iv.setInterviewTime(parseDateTime(body.get("time")));
        iv.setType(normalizeType(str(body.get("type"))));
        iv.setAddress(str(body.get("address")));
        String round = str(body.get("round"));
        iv.setRound(round == null || round.isBlank() ? "第一轮" : round);
        iv.setInterviewer(str(body.get("interviewer")));
        iv.setStatus("pending");
        iv.setCreatedAt(LocalDateTime.now());
        interviewMapper.insert(iv);
        String fromStatus = app.getStatus();
        app.setStatus("interview");
        applicationMapper.updateById(app);
        applicationStatusLogService.record(app.getId(), fromStatus, "interview", "安排面试");
        operationLogService.record("application", "update", app.getId(), "安排面试：" + iv.getRound());
        fill(iv, app);
        return iv;
    }

    public List<Interview> myInterviews() {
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

    @Transactional(rollbackFor = Exception.class)
    public Offer sendOffer(Map<String, Object> body) {
        User u = currentUser();
        Long applicationId = parseLong(body.get("applicationId"));
        Application app = applicationMapper.selectById(applicationId);
        if (app == null || !app.getCompanyId().equals(u.getId())) {
            throw new BusinessException(404, "投递记录不存在");
        }
        Offer o = new Offer();
        o.setApplicationId(app.getId());
        o.setSalary(str(body.get("salary")));
        o.setDescription(str(body.get("description")));
        o.setEntryDate(parseDate(body.get("entryDate")));
        o.setExpireAt(parseDateTime(body.get("expireAt")));
        o.setStatus("pending");
        o.setCreatedAt(LocalDateTime.now());
        offerMapper.insert(o);
        operationLogService.record("application", "update", app.getId(), "发放 Offer：" + o.getSalary());
        fill(o, app);
        return o;
    }

    public List<Offer> myOffers() {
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

    private Map<Long, Application> myApplicationMap() {
        List<Application> apps = applicationMapper.selectList(new LambdaQueryWrapper<Application>()
                .eq(Application::getCompanyId, UserContext.getUserId()));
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

    private User currentUser() {
        User u = userMapper.selectById(UserContext.getUserId());
        if (u == null) throw new BusinessException(401, "用户不存在");
        return u;
    }

    private String normalizeType(String type) {
        if (type == null) return null;
        return switch (type) {
            case "线上", "online" -> "online";
            case "线下", "offline" -> "offline";
            default -> type;
        };
    }

    private LocalDateTime parseDateTime(Object o) {
        String s = str(o);
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDateTime.parse(s, DATE_TIME);
        } catch (Exception e) {
            try {
                return LocalDateTime.parse(s);
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private LocalDate parseDate(Object o) {
        String s = str(o);
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private Long parseLong(Object o) {
        if (o == null) throw new BusinessException(400, "缺少参数");
        try {
            return Long.valueOf(String.valueOf(o));
        } catch (NumberFormatException e) {
            throw new BusinessException(400, "参数格式错误");
        }
    }
}
