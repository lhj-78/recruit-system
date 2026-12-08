package com.college.recruitment.service;

import com.college.recruitment.entity.Announcement;
import com.college.recruitment.entity.CompanyProfile;
import com.college.recruitment.entity.Job;
import com.college.recruitment.entity.JobseekerProfile;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.AnnouncementMapper;
import com.college.recruitment.mapper.CompanyProfileMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.JobseekerProfileMapper;
import com.college.recruitment.mapper.UserMapper;
import com.college.recruitment.util.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 首次启动时初始化演示数据（仅当用户表为空时执行）。
 */
@Component
@Order(20)
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final JobseekerProfileMapper jobseekerProfileMapper;
    private final CompanyProfileMapper companyProfileMapper;
    private final JobMapper jobMapper;
    private final AnnouncementMapper announcementMapper;

    public DataInitializer(UserMapper userMapper, JobseekerProfileMapper jobseekerProfileMapper,
                           CompanyProfileMapper companyProfileMapper, JobMapper jobMapper,
                           AnnouncementMapper announcementMapper) {
        this.userMapper = userMapper;
        this.jobseekerProfileMapper = jobseekerProfileMapper;
        this.companyProfileMapper = companyProfileMapper;
        this.jobMapper = jobMapper;
        this.announcementMapper = announcementMapper;
    }

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(PasswordUtil.hash("admin123"));
        admin.setRole("admin");
        admin.setName("就业办管理员");
        admin.setEmail("admin@college.edu.cn");
        admin.setPhone("13800000000");
        admin.setStatus("active");
        admin.setCreatedAt(now);
        userMapper.insert(admin);

        User jobseeker = new User();
        jobseeker.setUsername("student");
        jobseeker.setPassword(PasswordUtil.hash("student123"));
        jobseeker.setRole("jobseeker");
        jobseeker.setName("张三");
        jobseeker.setEmail("zhangsan@student.edu.cn");
        jobseeker.setPhone("13900000001");
        jobseeker.setStatus("active");
        jobseeker.setCreatedAt(now);
        userMapper.insert(jobseeker);

        JobseekerProfile jp = new JobseekerProfile();
        jp.setUserId(jobseeker.getId());
        jp.setRealName("张三");
        jp.setGender("男");
        jp.setPhone(jobseeker.getPhone());
        jp.setEmail(jobseeker.getEmail());
        jp.setCurrentCity("上海");
        jp.setEducationLevel("本科");
        jp.setSchool("XX 大学");
        jp.setMajor("计算机科学与技术");
        jp.setGraduationYear("2026");
        jp.setWorkYears(0);
        jp.setCurrentStatus("student");
        jp.setIntentionJob("后端开发");
        jp.setIntentionCity("上海");
        jp.setIntentionSalary("10-15K");
        jp.setEducationJson("""
                [{"school":"XX 大学","major":"计算机科学与技术","degree":"本科","start":"2022-09","end":"2026-06"}]
                """);
        jp.setProjectsJson("""
                [{"name":"校园二手交易平台","desc":"负责后端接口开发，使用 Spring Boot + MySQL。"}]
                """);
        jp.setWorkExperiencesJson("""
                [{"company":"某科技公司","role":"后端开发实习生","desc":"参与订单系统模块开发与测试。"}]
                """);
        jp.setSkills("Java、Spring Boot、MySQL、Vue、Git");
        jp.setCompletionRate(80);
        jp.setCreatedAt(now);
        jobseekerProfileMapper.insert(jp);

        User company = new User();
        company.setUsername("company");
        company.setPassword(PasswordUtil.hash("company123"));
        company.setRole("enterprise");
        company.setName("星辰科技 HR");
        company.setEmail("hr@xingchen.com");
        company.setPhone("13700000002");
        company.setStatus("active");
        company.setCreatedAt(now);
        userMapper.insert(company);

        CompanyProfile cp = new CompanyProfile();
        cp.setUserId(company.getId());
        cp.setCompanyName("星辰科技有限公司");
        cp.setCreditCode("91110000XXXXXXXXX");
        cp.setIndustry("互联网");
        cp.setScale("100-499人");
        cp.setAddress("上海市浦东新区");
        cp.setContact("李经理");
        cp.setContactPhone("13700000002");
        cp.setIntro("专注企业级 SaaS 与人工智能产品研发的高新技术企业。");
        cp.setVerified("approved");
        cp.setVerifiedAt(now);
        cp.setCreatedAt(now);
        companyProfileMapper.insert(cp);

        Job j1 = new Job();
        j1.setCompanyId(company.getId());
        j1.setCompanyName(cp.getCompanyName());
        j1.setTitle("Java 后端开发工程师（校招）");
        j1.setCategory("技术研发");
        j1.setSalaryText("10-15K");
        j1.setSalaryMin(10000);
        j1.setSalaryMax(15000);
        j1.setLocation("上海");
        j1.setEducation("本科");
        j1.setExperience("应届生");
        j1.setHeadcount(5);
        j1.setResponsibilities("负责核心业务系统后端开发、接口设计与性能优化。");
        j1.setRequirements("计算机相关专业，熟悉 Java/Spring，有项目经验优先。");
        j1.setStatus("published");
        j1.setPublishedAt(now);
        j1.setCreatedAt(now);
        jobMapper.insert(j1);

        Job j2 = new Job();
        j2.setCompanyId(company.getId());
        j2.setCompanyName(cp.getCompanyName());
        j2.setTitle("前端开发工程师（校招）");
        j2.setCategory("技术研发");
        j2.setSalaryText("10-15K");
        j2.setSalaryMin(10000);
        j2.setSalaryMax(15000);
        j2.setLocation("上海");
        j2.setEducation("本科");
        j2.setExperience("应届生");
        j2.setHeadcount(3);
        j2.setResponsibilities("负责 Web 前端页面开发与交互实现。");
        j2.setRequirements("熟悉 HTML/CSS/JS 与 Vue/React 任一框架。");
        j2.setStatus("published");
        j2.setPublishedAt(now);
        j2.setCreatedAt(now);
        jobMapper.insert(j2);

        Announcement a = new Announcement();
        a.setTitle("2026 届秋季校园招聘启动通知");
        a.setContent("学院秋季校园招聘已正式启动，欢迎各企业入驻发布职位，欢迎同学积极投递。");
        a.setPublisherId(admin.getId());
        a.setStatus("published");
        a.setCreatedAt(now);
        announcementMapper.insert(a);
    }
}
