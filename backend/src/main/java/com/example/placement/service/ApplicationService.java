package com.example.placement.service;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ApplicationService {
    /** Allowed status transitions in the recruitment workflow. */
    private static final Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS = new EnumMap<>(ApplicationStatus.class);
    static {
        TRANSITIONS.put(ApplicationStatus.APPLIED, EnumSet.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.SHORTLISTED, EnumSet.of(ApplicationStatus.INTERVIEW, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.INTERVIEW, EnumSet.of(ApplicationStatus.SELECTED, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.SELECTED, EnumSet.noneOf(ApplicationStatus.class));
        TRANSITIONS.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    private final ApplicationRepository applications;
    private final JobService jobService;
    private final StudentProfileRepository studentProfiles;
    private final NotificationService notifications;

    public ApplicationService(ApplicationRepository applications, JobService jobService,
                              StudentProfileRepository studentProfiles, NotificationService notifications) {
        this.applications = applications;
        this.jobService = jobService;
        this.studentProfiles = studentProfiles;
        this.notifications = notifications;
    }

    private ApplicationResponse toDto(Application a) {
        return ApplicationResponse.from(a, studentProfiles.findByUserId(a.getStudent().getId()).orElse(null));
    }

    @Transactional
    public ApplicationResponse apply(User student, Long jobId, ApplyRequest req) {
        Job job = jobService.find(jobId);
        if (job.getStatus() != JobStatus.OPEN) throw ApiException.badRequest("This job is closed");
        if (job.getLastDate() != null && job.getLastDate().isBefore(LocalDate.now()))
            throw ApiException.badRequest("The application deadline has passed");
        if (applications.existsByStudentIdAndJobId(student.getId(), jobId))
            throw ApiException.conflict("You have already applied to this job");

        Application a = new Application();
        a.setStudent(student);
        a.setJob(job);
        String resume = req == null ? null : req.resumePath();
        if (resume == null || resume.isBlank()) {
            resume = studentProfiles.findByUserId(student.getId()).map(StudentProfile::getResumePath).orElse(null);
        }
        a.setResumePath(resume);
        applications.save(a);

        notifications.notify(student, "Your application for " + job.getTitle() + " has been submitted.", "APPLICATION_SUBMITTED");
        notifications.notify(job.getRecruiter(), student.getFullName() + " applied for " + job.getTitle() + ".", "NEW_APPLICATION");
        return toDto(a);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> mine(User student) {
        return applications.findByStudentIdOrderByAppliedAtDesc(student.getId()).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> forJob(User user, Long jobId) {
        Job job = jobService.find(jobId);
        JobService.assertOwnerOrAdmin(user, job);
        return applications.findByJobIdOrderByAppliedAtDesc(jobId).stream().map(this::toDto).toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(User user, Long id, ApplicationStatus next) {
        Application a = find(id);
        JobService.assertOwnerOrAdmin(user, a.getJob());
        if (!TRANSITIONS.get(a.getStatus()).contains(next))
            throw ApiException.badRequest("Cannot change status from " + a.getStatus() + " to " + next);
        a.setStatus(next);
        notifications.notify(a.getStudent(), switch (next) {
            case SHORTLISTED -> "🎉 You have been shortlisted for " + a.getJob().getTitle() + ".";
            case INTERVIEW -> "You have moved to the interview stage for " + a.getJob().getTitle() + ".";
            case SELECTED -> "🎉 Congratulations! You have been selected for " + a.getJob().getTitle() + ".";
            case REJECTED -> "Your application for " + a.getJob().getTitle() + " was not successful this time.";
            default -> "Your application status changed to " + next + ".";
        }, "APPLICATION_" + next.name());
        return toDto(a);
    }

    public Application find(Long id) {
        return applications.findById(id).orElseThrow(() -> ApiException.notFound("Application"));
    }
}
