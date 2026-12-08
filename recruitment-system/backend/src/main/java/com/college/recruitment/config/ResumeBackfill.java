package com.college.recruitment.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 一次性回填：为已有 jobseeker_profile 且尚无简历的求职者生成一份默认简历，
 * 保证历史用户升级到「多份简历」后仍可正常投递。
 */
@Component
@Order(10)
public class ResumeBackfill implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public ResumeBackfill(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        jdbcTemplate.update("""
                INSERT INTO resume (jobseeker_id, name, public_flag, default_flag, real_name, gender, phone, email,
                    current_city, education_level, school, major, graduation_year, work_years,
                    intention_job, intention_city, intention_salary, education_json, work_experiences_json,
                    projects_json, skills, self_evaluation, created_at)
                SELECT p.user_id, '默认简历', 1, 1, p.real_name, p.gender, p.phone, p.email,
                       p.current_city, p.education_level, p.school, p.major, p.graduation_year, IFNULL(p.work_years, 0),
                       p.intention_job, p.intention_city, p.intention_salary,
                       IFNULL(p.education_json, '[]'), IFNULL(p.work_experiences_json, '[]'),
                       IFNULL(p.projects_json, '[]'), p.skills, p.self_evaluation, IFNULL(p.created_at, NOW())
                FROM jobseeker_profile p
                WHERE NOT EXISTS (SELECT 1 FROM resume r WHERE r.jobseeker_id = p.user_id)
                """);
    }
}
