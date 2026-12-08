package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Announcement;
import com.college.recruitment.entity.Job;
import com.college.recruitment.service.AdminService;
import com.college.recruitment.service.AnnouncementService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AnnouncementService announcementService;

    public AdminController(AdminService adminService, AnnouncementService announcementService) {
        this.adminService = adminService;
        this.announcementService = announcementService;
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(adminService.stats());
    }

    @GetMapping("/enterprises")
    public Result<List<Map<String, Object>>> enterprises() {
        return Result.ok(adminService.enterprises());
    }

    @PutMapping("/enterprises/{id}/status")
    public Result<Void> enterpriseStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.updateEnterpriseStatus(id, str(body.get("status")));
        return Result.ok();
    }

    @GetMapping("/students")
    public Result<List<Map<String, Object>>> students() {
        return Result.ok(adminService.students());
    }

    @PutMapping("/students/{id}/status")
    public Result<Void> studentStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.updateStudentStatus(id, str(body.get("status")));
        return Result.ok();
    }

    @GetMapping("/jobs")
    public Result<List<Job>> jobs() {
        return Result.ok(adminService.jobs());
    }

    @PutMapping("/jobs/{id}/status")
    public Result<Void> jobStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.updateJobStatus(id, str(body.get("status")));
        return Result.ok();
    }

    @PostMapping("/announcements")
    public Result<Announcement> createAnnouncement(@RequestBody Map<String, Object> body) {
        return Result.ok(announcementService.create(str(body.get("title")), str(body.get("content"))));
    }

    @PutMapping("/announcements/{id}")
    public Result<Announcement> updateAnnouncement(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(announcementService.update(id, str(body.get("title")), str(body.get("content"))));
    }

    @DeleteMapping("/announcements/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.ok();
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
