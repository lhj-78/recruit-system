package com.college.recruitment.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 轻量级结构迁移：将旧的 t_* 宽表数据一次性迁移到新的拆分表结构。
 * 新库由 schema.sql 直接建好，无需迁移。
 */
@Component
@Order(0)
public class SchemaMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public SchemaMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        if (!tableExists("t_user") || count("`user`") > 0) {
            return;
        }
        migrateUsers();
        migrateJobseekerProfiles();
        migrateCompanyProfiles();
        if (tableExists("t_job")) migrateJobs();
        if (tableExists("t_application")) migrateApplications();
        if (tableExists("t_interview")) migrateInterviews();
        if (tableExists("t_offer")) migrateOffers();
        if (tableExists("t_announcement")) migrateAnnouncements();
    }

    private void migrateUsers() {
        jdbcTemplate.update("""
                INSERT INTO `user` (id, username, password, role, name, email, phone, status, created_at)
                SELECT id, username, password,
                       CASE WHEN role = 'student' THEN 'jobseeker' ELSE role END,
                       name, email, phone,
                       CASE WHEN status IN ('active','disabled') THEN status ELSE 'active' END,
                       IFNULL(created_at, NOW())
                FROM t_user
                """);
    }

    private void migrateJobseekerProfiles() {
        jdbcTemplate.update("""
                INSERT INTO jobseeker_profile (user_id, real_name, gender, phone, email, current_city,
                    education_level, school, major, graduation_year, work_years, current_status,
                    intention_job, intention_city, intention_salary, education_json, work_experiences_json,
                    projects_json, skills, self_evaluation, completion_rate, created_at)
                SELECT id, name, gender, phone, email, intention_city,
                       NULL,
                       CASE WHEN JSON_VALID(education_json)
                            THEN JSON_UNQUOTE(JSON_EXTRACT(education_json, '$[0].school')) ELSE NULL END,
                       major,
                       REPLACE(grade, '届', ''),
                       0, 'student',
                       intention_job, intention_city, intention_salary,
                       IF(JSON_VALID(education_json), education_json, '[]'),
                       IF(JSON_VALID(internships_json), internships_json, '[]'),
                       IF(JSON_VALID(projects_json), projects_json, '[]'),
                       skills, NULL, 60, IFNULL(created_at, NOW())
                FROM t_user
                WHERE role = 'student'
                """);
    }

    private void migrateCompanyProfiles() {
        jdbcTemplate.update("""
                INSERT INTO company_profile (user_id, company_name, credit_code, industry, `scale`,
                    address, contact, contact_phone, intro, verified, verified_at, created_at)
                SELECT id, company_name, credit_code, industry, `scale`,
                       address, contact, contact_phone, intro,
                       CASE WHEN verified IN ('pending','approved','rejected') THEN verified ELSE 'pending' END,
                       CASE WHEN verified = 'approved' THEN IFNULL(created_at, NOW()) ELSE NULL END,
                       IFNULL(created_at, NOW())
                FROM t_user
                WHERE role = 'enterprise'
                """);
    }

    private void migrateJobs() {
        jdbcTemplate.update("""
                INSERT INTO job (id, company_id, company_name, title, category, salary_text, location,
                    education, headcount, responsibilities, requirements, status, published_at, created_at)
                SELECT id, IFNULL(company_id, 0), company_name, title, category, salary, location,
                       education, GREATEST(IFNULL(headcount, 1), 1), responsibilities, requirements,
                       CASE WHEN status IN ('draft','pending','published','unpublished','rejected')
                            THEN status ELSE 'pending' END,
                       CASE WHEN status = 'published' THEN IFNULL(created_at, NOW()) ELSE NULL END,
                       IFNULL(created_at, NOW())
                FROM t_job
                """);
    }

    private void migrateApplications() {
        jdbcTemplate.update("""
                INSERT INTO application (id, job_id, job_title, company_id, company_name,
                    jobseeker_id, jobseeker_name, jobseeker_major, status, created_at)
                SELECT a.id, IFNULL(a.job_id, 0), a.job_title,
                       IFNULL(IFNULL(a.company_id, j.company_id), 0), j.company_name,
                       IFNULL(a.student_id, 0), a.student_name, a.student_major,
                       CASE a.status
                            WHEN 'applied' THEN 'pending'
                            WHEN 'interviewing' THEN 'interview'
                            WHEN 'viewed' THEN 'viewed'
                            WHEN 'shortlisted' THEN 'shortlisted'
                            WHEN 'hired' THEN 'hired'
                            WHEN 'rejected' THEN 'rejected'
                            ELSE 'pending' END,
                       IFNULL(a.created_at, NOW())
                FROM t_application a
                LEFT JOIN t_job j ON a.job_id = j.id
                """);
    }

    private void migrateInterviews() {
        jdbcTemplate.update("""
                INSERT INTO interview (id, application_id, interview_time, `type`, address, `round`, status, created_at)
                SELECT id, IFNULL(application_id, 0),
                       STR_TO_DATE(NULLIF(interview_time, ''), '%Y-%m-%d %H:%i:%s'),
                       CASE `type`
                            WHEN '线上' THEN 'online'
                            WHEN '线下' THEN 'offline'
                            WHEN 'online' THEN 'online'
                            WHEN 'offline' THEN 'offline'
                            ELSE NULL END,
                       address,
                       IFNULL(NULLIF(`round`, ''), '第一轮'),
                       CASE WHEN status IN ('pending','confirmed','declined') THEN status ELSE 'pending' END,
                       IFNULL(created_at, NOW())
                FROM t_interview
                """);
    }

    private void migrateOffers() {
        jdbcTemplate.update("""
                INSERT INTO offer (id, application_id, salary, description, status, created_at)
                SELECT id, IFNULL(application_id, 0), salary, description,
                       CASE WHEN status IN ('pending','accepted','declined') THEN status ELSE 'pending' END,
                       IFNULL(created_at, NOW())
                FROM t_offer
                """);
    }

    private void migrateAnnouncements() {
        jdbcTemplate.update("""
                INSERT INTO announcement (id, title, content, status, created_at)
                SELECT id, IFNULL(title, ''), content, 'published', IFNULL(created_at, NOW())
                FROM t_announcement
                """);
    }

    private boolean tableExists(String table) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class, table);
        return n != null && n > 0;
    }

    private long count(String table) {
        Long n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }
}
