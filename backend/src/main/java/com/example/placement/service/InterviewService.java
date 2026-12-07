package com.example.placement.service;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.InterviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class InterviewService {
    private final InterviewRepository interviews;
    private final ApplicationService applicationService;
    private final NotificationService notifications;

    public InterviewService(InterviewRepository interviews, ApplicationService applicationService,
                            NotificationService notifications) {
        this.interviews = interviews;
        this.applicationService = applicationService;
        this.notifications = notifications;
    }

    @Transactional
    public InterviewResponse schedule(User user, Long applicationId, InterviewRequest r) {
        Application a = applicationService.find(applicationId);
        JobService.assertOwnerOrAdmin(user, a.getJob());
        if (a.getStatus() != ApplicationStatus.SHORTLISTED && a.getStatus() != ApplicationStatus.INTERVIEW)
            throw ApiException.badRequest("Interviews can only be scheduled for shortlisted candidates");
        if (r.scheduledAt().isBefore(LocalDateTime.now()))
            throw ApiException.badRequest("Interview time must be in the future");

        Interview i = new Interview();
        i.setApplication(a);
        i.setScheduledAt(r.scheduledAt());
        i.setInterviewType(r.interviewType());
        i.setMeetingLink(r.meetingLink());
        interviews.save(i);

        if (a.getStatus() == ApplicationStatus.SHORTLISTED) a.setStatus(ApplicationStatus.INTERVIEW);

        notifications.notify(a.getStudent(), r.interviewType() + " interview scheduled for " + a.getJob().getTitle()
                + " on " + r.scheduledAt().format(DateTimeFormatter.ofPattern("d MMM yyyy 'at' hh:mm a")) + ".",
                "INTERVIEW_SCHEDULED");
        return InterviewResponse.from(i);
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> mine(User user) {
        List<Interview> list = switch (user.getRole()) {
            case STUDENT -> interviews.findByApplicationStudentIdOrderByScheduledAtAsc(user.getId());
            case RECRUITER -> interviews.findByApplicationJobRecruiterIdOrderByScheduledAtAsc(user.getId());
            case ADMIN -> interviews.findAll();
        };
        return list.stream().map(InterviewResponse::from).toList();
    }
}
