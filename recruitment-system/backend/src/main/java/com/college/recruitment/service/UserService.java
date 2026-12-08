package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.dto.LoginRequest;
import com.college.recruitment.dto.RegisterRequest;
import com.college.recruitment.entity.CompanyProfile;
import com.college.recruitment.entity.JobseekerProfile;
import com.college.recruitment.entity.User;
import com.college.recruitment.mapper.CompanyProfileMapper;
import com.college.recruitment.mapper.JobseekerProfileMapper;
import com.college.recruitment.mapper.UserMapper;
import com.college.recruitment.util.JwtUtil;
import com.college.recruitment.util.PasswordUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final JobseekerProfileMapper jobseekerProfileMapper;
    private final CompanyProfileMapper companyProfileMapper;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public UserService(UserMapper userMapper, JobseekerProfileMapper jobseekerProfileMapper,
                       CompanyProfileMapper companyProfileMapper, JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.jobseekerProfileMapper = jobseekerProfileMapper;
        this.companyProfileMapper = companyProfileMapper;
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    // ---------------- 认证 ----------------
    public Map<String, Object> login(LoginRequest req) {
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername()));
        if (u == null || !u.getPassword().equals(PasswordUtil.hash(req.getPassword()))) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (req.getRole() != null && !req.getRole().equals(u.getRole())) {
            throw new BusinessException(401, "账号角色不匹配");
        }
        if (!"active".equals(u.getStatus())) {
            throw new BusinessException(403, "账号已被禁用");
        }
        String token = jwtUtil.generate(u.getId(), u.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toVO(u));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> register(RegisterRequest req) {
        if (req.getUsername() == null || req.getPassword() == null || req.getRole() == null) {
            throw new BusinessException(400, "缺少必要字段");
        }
        if (!"jobseeker".equals(req.getRole()) && !"enterprise".equals(req.getRole())) {
            throw new BusinessException(400, "非法角色");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BusinessException(409, "用户名已存在");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(PasswordUtil.hash(req.getPassword()));
        u.setRole(req.getRole());
        u.setName(req.getName() != null ? req.getName() : req.getUsername());
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        u.setStatus("active");
        u.setCreatedAt(LocalDateTime.now());
        userMapper.insert(u);

        if ("jobseeker".equals(req.getRole())) {
            JobseekerProfile p = new JobseekerProfile();
            p.setUserId(u.getId());
            p.setRealName(u.getName());
            p.setEmail(req.getEmail());
            p.setPhone(req.getPhone());
            p.setWorkYears(0);
            p.setCurrentStatus("student");
            p.setEducationJson("[]");
            p.setWorkExperiencesJson("[]");
            p.setProjectsJson("[]");
            p.setCompletionRate(20);
            p.setCreatedAt(LocalDateTime.now());
            jobseekerProfileMapper.insert(p);
        } else {
            CompanyProfile c = new CompanyProfile();
            c.setUserId(u.getId());
            c.setContact(req.getName());
            c.setContactPhone(req.getPhone());
            c.setVerified("pending");
            c.setCreatedAt(LocalDateTime.now());
            companyProfileMapper.insert(c);
        }
        return toVO(u);
    }

    // ---------------- 我的信息 ----------------
    public Map<String, Object> me() {
        return toVO(requireCurrentUser());
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateProfile(Map<String, Object> body) {
        User u = requireCurrentUser();
        if (body.get("name") != null) u.setName(str(body.get("name")));
        if (body.get("email") != null) u.setEmail(str(body.get("email")));
        if (body.get("phone") != null) u.setPhone(str(body.get("phone")));
        userMapper.updateById(u);

        if ("jobseeker".equals(u.getRole())) {
            JobseekerProfile p = jobseekerProfileMapper.selectById(u.getId());
            if (p != null) {
                p.setRealName(u.getName());
                p.setEmail(u.getEmail());
                p.setPhone(u.getPhone());
                Map<String, Object> jk = (Map<String, Object>) body.get("jobseeker");
                if (jk != null) {
                    if (jk.get("major") != null) p.setMajor(str(jk.get("major")));
                    if (jk.get("school") != null) p.setSchool(str(jk.get("school")));
                    if (jk.get("educationLevel") != null) p.setEducationLevel(str(jk.get("educationLevel")));
                    if (jk.get("graduationYear") != null) p.setGraduationYear(str(jk.get("graduationYear")));
                    if (jk.get("currentCity") != null) p.setCurrentCity(str(jk.get("currentCity")));
                }
                jobseekerProfileMapper.updateById(p);
            }
        }
        return toVO(u);
    }

    public void updatePassword(String oldPassword, String newPassword) {
        User u = requireCurrentUser();
        if (!u.getPassword().equals(PasswordUtil.hash(oldPassword))) {
            throw new BusinessException(400, "原密码错误");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException(400, "新密码至少 6 位");
        }
        u.setPassword(PasswordUtil.hash(newPassword));
        userMapper.updateById(u);
    }

    public Map<String, Object> updateResume(Map<String, Object> body) {
        User u = requireCurrentUser();
        if (!"jobseeker".equals(u.getRole())) {
            throw new BusinessException(403, "仅求职者可维护简历");
        }
        JobseekerProfile p = requireJobseekerProfile(u.getId());
        p.setGender(str(body.get("gender")));
        p.setSkills(str(body.get("skills")));
        p.setSelfEvaluation(str(body.get("selfEvaluation")));
        Map<String, Object> intention = (Map<String, Object>) body.get("intention");
        if (intention != null) {
            p.setIntentionJob(str(intention.get("jobType")));
            p.setIntentionCity(str(intention.get("city")));
            p.setIntentionSalary(str(intention.get("salary")));
        }
        p.setEducationJson(toJson(body.get("education")));
        p.setProjectsJson(toJson(body.get("projects")));
        p.setWorkExperiencesJson(toJson(body.get("workExperiences")));
        jobseekerProfileMapper.updateById(p);
        return toVO(u);
    }

    public Map<String, Object> updateCompany(Map<String, Object> body) {
        User u = requireCurrentUser();
        if (!"enterprise".equals(u.getRole())) {
            throw new BusinessException(403, "仅企业可维护企业信息");
        }
        CompanyProfile c = requireCompanyProfile(u.getId());
        c.setCompanyName(str(body.get("name")));
        c.setCreditCode(str(body.get("creditCode")));
        c.setIndustry(str(body.get("industry")));
        c.setScale(str(body.get("scale")));
        c.setAddress(str(body.get("address")));
        c.setContact(str(body.get("contact")));
        c.setContactPhone(str(body.get("contactPhone")));
        c.setIntro(str(body.get("intro")));
        if (!"approved".equals(c.getVerified())) {
            c.setVerified("pending");
        }
        c.setVerifyRemark(null);
        c.setVerifiedAt(null);
        c.setVerifiedBy(null);
        companyProfileMapper.updateById(c);
        return toVO(u);
    }

    // ---------------- 资料访问 ----------------
    public JobseekerProfile requireJobseekerProfile(Long userId) {
        JobseekerProfile p = jobseekerProfileMapper.selectById(userId);
        if (p == null) {
            throw new BusinessException(404, "求职者简历不存在");
        }
        return p;
    }

    public CompanyProfile requireCompanyProfile(Long userId) {
        CompanyProfile c = companyProfileMapper.selectById(userId);
        if (c == null) {
            throw new BusinessException(404, "企业档案不存在");
        }
        return c;
    }

    /** 投递时生成的简历快照 JSON。 */
    public String resumeSnapshot(Long userId) {
        User u = userMapper.selectById(userId);
        if (u == null) return "{}";
        try {
            return objectMapper.writeValueAsString(toVO(u).get("resume"));
        } catch (Exception e) {
            return "{}";
        }
    }

    // ---------------- VO ----------------
    public Map<String, Object> toVO(User u) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", u.getId());
        vo.put("username", u.getUsername());
        vo.put("role", u.getRole());
        vo.put("name", u.getName());
        vo.put("email", u.getEmail());
        vo.put("phone", u.getPhone());
        vo.put("status", u.getStatus());
        vo.put("createdAt", u.getCreatedAt());

        if ("jobseeker".equals(u.getRole())) {
            JobseekerProfile p = jobseekerProfileMapper.selectById(u.getId());
            if (p != null) {
                Map<String, Object> jobseeker = new HashMap<>();
                jobseeker.put("realName", p.getRealName());
                jobseeker.put("gender", p.getGender());
                jobseeker.put("birthDate", p.getBirthDate());
                jobseeker.put("phone", p.getPhone());
                jobseeker.put("email", p.getEmail());
                jobseeker.put("currentCity", p.getCurrentCity());
                jobseeker.put("educationLevel", p.getEducationLevel());
                jobseeker.put("school", p.getSchool());
                jobseeker.put("major", p.getMajor());
                jobseeker.put("graduationYear", p.getGraduationYear());
                jobseeker.put("workYears", p.getWorkYears());
                jobseeker.put("currentStatus", p.getCurrentStatus());
                jobseeker.put("intentionJob", p.getIntentionJob());
                jobseeker.put("intentionCity", p.getIntentionCity());
                jobseeker.put("intentionSalary", p.getIntentionSalary());
                jobseeker.put("skills", p.getSkills());
                jobseeker.put("selfEvaluation", p.getSelfEvaluation());
                jobseeker.put("completionRate", p.getCompletionRate());
                vo.put("jobseeker", jobseeker);

                Map<String, Object> resume = new HashMap<>();
                resume.put("gender", p.getGender());
                resume.put("skills", p.getSkills());
                resume.put("selfEvaluation", p.getSelfEvaluation());
                Map<String, Object> intention = new HashMap<>();
                intention.put("jobType", p.getIntentionJob());
                intention.put("city", p.getIntentionCity());
                intention.put("salary", p.getIntentionSalary());
                resume.put("intention", intention);
                resume.put("education", parseJsonArray(p.getEducationJson()));
                resume.put("projects", parseJsonArray(p.getProjectsJson()));
                resume.put("workExperiences", parseJsonArray(p.getWorkExperiencesJson()));
                vo.put("resume", resume);
            }
        } else if ("enterprise".equals(u.getRole())) {
            CompanyProfile c = companyProfileMapper.selectById(u.getId());
            if (c != null) {
                Map<String, Object> company = new HashMap<>();
                company.put("name", c.getCompanyName());
                company.put("creditCode", c.getCreditCode());
                company.put("industry", c.getIndustry());
                company.put("scale", c.getScale());
                company.put("address", c.getAddress());
                company.put("contact", c.getContact());
                company.put("contactPhone", c.getContactPhone());
                company.put("intro", c.getIntro());
                company.put("verified", c.getVerified());
                company.put("verifyRemark", c.getVerifyRemark());
                vo.put("company", company);
            }
        }
        return vo;
    }

    public User requireCurrentUser() {
        Long id = UserContext.getUserId();
        User u = userMapper.selectById(id);
        if (u == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return u;
    }

    // ---------------- 辅助 ----------------
    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private String toJson(Object o) {
        if (o == null) return "[]";
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<Object> parseJsonArray(String json) {
        if (json == null || json.isBlank()) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
