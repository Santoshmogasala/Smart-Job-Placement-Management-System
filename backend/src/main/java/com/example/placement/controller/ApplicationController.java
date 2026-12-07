package com.example.placement.controller;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.User;
import com.example.placement.service.ApplicationService;
import com.example.placement.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApplicationController {
    private final ApplicationService applications;
    private final InterviewService interviews;

    public ApplicationController(ApplicationService applications, InterviewService interviews) {
        this.applications = applications;
        this.interviews = interviews;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/applications/me")
    public List<ApplicationResponse> mine(@AuthenticationPrincipal User u) { return applications.mine(u); }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse status(@AuthenticationPrincipal User u, @PathVariable Long id,
                                      @Valid @RequestBody StatusRequest r) {
        return applications.updateStatus(u, id, r.status());
    }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @PostMapping("/applications/{id}/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse schedule(@AuthenticationPrincipal User u, @PathVariable Long id,
                                      @Valid @RequestBody InterviewRequest r) {
        return interviews.schedule(u, id, r);
    }

    @GetMapping("/interviews/me")
    public List<InterviewResponse> myInterviews(@AuthenticationPrincipal User u) { return interviews.mine(u); }
}
