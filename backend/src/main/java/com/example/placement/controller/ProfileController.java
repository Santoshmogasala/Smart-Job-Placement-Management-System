package com.example.placement.controller;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.User;
import com.example.placement.service.ProfileService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student")
    public StudentProfileDto student(@AuthenticationPrincipal User u) { return profiles.getStudent(u); }

    @PreAuthorize("hasRole('STUDENT')")
    @PutMapping("/student")
    public StudentProfileDto updateStudent(@AuthenticationPrincipal User u, @RequestBody StudentProfileDto d) {
        return profiles.updateStudent(u, d);
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/recruiter")
    public RecruiterProfileDto recruiter(@AuthenticationPrincipal User u) { return profiles.getRecruiter(u); }

    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/recruiter")
    public RecruiterProfileDto updateRecruiter(@AuthenticationPrincipal User u, @RequestBody RecruiterProfileDto d) {
        return profiles.updateRecruiter(u, d);
    }
}
