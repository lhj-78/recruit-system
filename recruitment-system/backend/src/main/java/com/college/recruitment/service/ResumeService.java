package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Resume;
import com.college.recruitment.mapper.ResumeMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 求职者简历（支持多份）。
 */
@Service
public class ResumeService {

    private final ResumeMapper resumeMapper;
    private final ObjectMapper objectMapper;

    public ResumeService(ResumeMapper resumeMapper, ObjectMapper objectMapper) {
        this.resumeMapper = resumeMapper;
        this.objectMapper = objectMapper;
    }

    public List<Map<String, Object>> list() {
        Long uid = requireJobseeker();
        return resumeMapper.selectList(new LambdaQueryWrapper<Resume>()
                        .eq(Resume::getJobseekerId, uid)
                        .orderByDesc(Resume::getDefaultFlag)
                        .orderByDesc(Resume::getUpdatedAt)
                        .orderByDesc(Resume::getId))
                .stream().map(this::toVO).toList();
    }

    public Map<String, Object> get(Long id) {
        return toVO(requireOwnResume(id));
    }

    public Map<String, Object> create(Map<String, Object> body) {
        Long uid = requireJobseeker();
        Resume r = new Resume();
        r.setJobseekerId(uid);
        applyBody(r, body);
        long count = resumeMapper.selectCount(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getJobseekerId, uid));
        r.setDefaultFlag(count == 0 ? 1 : 0);
        if (r.getPublicFlag() == null) r.setPublicFlag(1);
        if (r.getWorkYears() == null) r.setWorkYears(0);
        r.setCreatedAt(LocalDateTime.now());
        resumeMapper.insert(r);
        return toVO(r);
    }

    public Map<String, Object> update(Long id, Map<String, Object> body) {
        Resume r = requireOwnResume(id);
        applyBody(r, body);
        resumeMapper.updateById(r);
        return toVO(r);
    }

    public void delete(Long id) {
        Resume r = requireOwnResume(id);
        resumeMapper.deleteById(r.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setDefault(Long id) {
        Long uid = requireJobseeker();
        Resume r = resumeMapper.selectById(id);
        if (r == null || !r.getJobseekerId().equals(uid)) {
            throw new BusinessException(404, "简历不存在");
        }
        resumeMapper.update(null, new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getJobseekerId, uid)
                .set(Resume::getDefaultFlag, 0));
        r.setDefaultFlag(1);
        resumeMapper.updateById(r);
        return toVO(r);
    }

    // ---------------- 供投递调用 ----------------

    /** 校验归属并返回简历实体。 */
    public Resume requireOwnResume(Long id) {
        Long uid = requireJobseeker();
        Resume r = resumeMapper.selectById(id);
        if (r == null || !r.getJobseekerId().equals(uid)) {
            throw new BusinessException(404, "简历不存在");
        }
        return r;
    }

    /** 生成投递时刻的简历快照 JSON。 */
    public String toSnapshotJson(Resume r) {
        Map<String, Object> snap = new HashMap<>();
        snap.put("name", r.getRealName());
        snap.put("gender", r.getGender());
        snap.put("phone", r.getPhone());
        snap.put("email", r.getEmail());
        snap.put("currentCity", r.getCurrentCity());
        snap.put("educationLevel", r.getEducationLevel());
        snap.put("school", r.getSchool());
        snap.put("major", r.getMajor());
        snap.put("graduationYear", r.getGraduationYear());
        snap.put("workYears", r.getWorkYears());
        snap.put("skills", r.getSkills());
        snap.put("selfEvaluation", r.getSelfEvaluation());
        Map<String, Object> intention = new HashMap<>();
        intention.put("jobType", r.getIntentionJob());
        intention.put("city", r.getIntentionCity());
        intention.put("salary", r.getIntentionSalary());
        snap.put("intention", intention);
        snap.put("education", parseJsonArray(r.getEducationJson()));
        snap.put("projects", parseJsonArray(r.getProjectsJson()));
        snap.put("workExperiences", parseJsonArray(r.getWorkExperiencesJson()));
        try {
            return objectMapper.writeValueAsString(snap);
        } catch (Exception e) {
            return "{}";
        }
    }

    // ---------------- 内部 ----------------

    private Long requireJobseeker() {
        if (!"jobseeker".equals(UserContext.getRole())) {
            throw new BusinessException(403, "仅求职者可维护简历");
        }
        return UserContext.getUserId();
    }

    private void applyBody(Resume r, Map<String, Object> body) {
        if (body.get("name") != null) r.setName(str(body.get("name")));
        if (body.get("publicFlag") != null) r.setPublicFlag(Integer.parseInt(String.valueOf(body.get("publicFlag"))));
        if (body.get("realName") != null) r.setRealName(str(body.get("realName")));
        if (body.get("gender") != null) r.setGender(str(body.get("gender")));
        if (body.get("phone") != null) r.setPhone(str(body.get("phone")));
        if (body.get("email") != null) r.setEmail(str(body.get("email")));
        if (body.get("currentCity") != null) r.setCurrentCity(str(body.get("currentCity")));
        if (body.get("educationLevel") != null) r.setEducationLevel(str(body.get("educationLevel")));
        if (body.get("school") != null) r.setSchool(str(body.get("school")));
        if (body.get("major") != null) r.setMajor(str(body.get("major")));
        if (body.get("graduationYear") != null) r.setGraduationYear(str(body.get("graduationYear")));
        if (body.get("workYears") != null) r.setWorkYears(Integer.parseInt(String.valueOf(body.get("workYears"))));
        if (body.get("skills") != null) r.setSkills(str(body.get("skills")));
        if (body.get("selfEvaluation") != null) r.setSelfEvaluation(str(body.get("selfEvaluation")));

        Map<String, Object> intention = (Map<String, Object>) body.get("intention");
        if (intention != null) {
            r.setIntentionJob(str(intention.get("jobType")));
            r.setIntentionCity(str(intention.get("city")));
            r.setIntentionSalary(str(intention.get("salary")));
        }
        if (body.get("education") != null) r.setEducationJson(toJson(body.get("education")));
        if (body.get("projects") != null) r.setProjectsJson(toJson(body.get("projects")));
        if (body.get("workExperiences") != null) r.setWorkExperiencesJson(toJson(body.get("workExperiences")));
    }

    private Map<String, Object> toVO(Resume r) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", r.getId());
        vo.put("jobseekerId", r.getJobseekerId());
        vo.put("name", r.getName());
        vo.put("publicFlag", r.getPublicFlag());
        vo.put("defaultFlag", r.getDefaultFlag());
        vo.put("realName", r.getRealName());
        vo.put("gender", r.getGender());
        vo.put("phone", r.getPhone());
        vo.put("email", r.getEmail());
        vo.put("currentCity", r.getCurrentCity());
        vo.put("educationLevel", r.getEducationLevel());
        vo.put("school", r.getSchool());
        vo.put("major", r.getMajor());
        vo.put("graduationYear", r.getGraduationYear());
        vo.put("workYears", r.getWorkYears());
        vo.put("skills", r.getSkills());
        vo.put("selfEvaluation", r.getSelfEvaluation());

        Map<String, Object> intention = new HashMap<>();
        intention.put("jobType", r.getIntentionJob());
        intention.put("city", r.getIntentionCity());
        intention.put("salary", r.getIntentionSalary());
        vo.put("intention", intention);

        vo.put("education", parseJsonArray(r.getEducationJson()));
        vo.put("projects", parseJsonArray(r.getProjectsJson()));
        vo.put("workExperiences", parseJsonArray(r.getWorkExperiencesJson()));
        vo.put("createdAt", r.getCreatedAt());
        vo.put("updatedAt", r.getUpdatedAt());
        return vo;
    }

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
