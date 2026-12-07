package com.example.placement.service;

import com.example.placement.dto.Dtos.UserResponse;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {
    private final UserRepository users;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final TestRepository tests;
    private final InterviewRepository interviews;
    private final TestAttemptRepository attempts;
    private final NotificationRepository notificationRepo;

    public AdminService(UserRepository users, JobRepository jobs, ApplicationRepository applications, TestRepository tests,
                        InterviewRepository interviews, TestAttemptRepository attempts, NotificationRepository notificationRepo) {
        this.users = users;
        this.jobs = jobs;
        this.applications = applications;
        this.tests = tests;
        this.interviews = interviews;
        this.attempts = attempts;
        this.notificationRepo = notificationRepo;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse setActive(User admin, Long id, boolean active) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User"));
        if (u.getId().equals(admin.getId())) throw ApiException.badRequest("You cannot deactivate your own account");
        u.setActive(active);
        return UserResponse.from(u);
    }

    /** Role-specific numbers for the dashboard cards. */
    @Transactional(readOnly = true)
    public Map<String, Long> dashboard(User u) {
        Map<String, Long> m = new LinkedHashMap<>();
        switch (u.getRole()) {
            case STUDENT -> {
                m.put("applied", applications.countByStudentId(u.getId()));
                m.put("shortlisted", applications.countByStudentIdAndStatus(u.getId(), ApplicationStatus.SHORTLISTED));
                m.put("interviews", interviews.countByApplicationStudentId(u.getId()));
                m.put("testsCompleted", attempts.countByStudentIdAndStatus(u.getId(), AttemptStatus.SUBMITTED));
                m.put("unreadNotifications", notificationRepo.countByUserIdAndReadAtIsNull(u.getId()));
            }
            case RECRUITER -> {
                m.put("jobsPosted", jobs.countByRecruiterId(u.getId()));
                m.put("applicants", applications.countByJobRecruiterId(u.getId()));
                m.put("shortlisted", applications.countByJobRecruiterIdAndStatus(u.getId(), ApplicationStatus.SHORTLISTED));
                m.put("interviews", interviews.countByApplicationJobRecruiterId(u.getId()));
                m.put("unreadNotifications", notificationRepo.countByUserIdAndReadAtIsNull(u.getId()));
            }
            case ADMIN -> {
                m.put("users", users.count());
                m.put("jobs", jobs.count());
                m.put("applications", applications.count());
                m.put("tests", tests.count());
            }
        }
        return m;
    }
}
