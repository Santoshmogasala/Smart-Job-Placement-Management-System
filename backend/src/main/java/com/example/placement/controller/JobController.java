package com.example.placement.controller;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.JobType;
import com.example.placement.entity.User;
import com.example.placement.service.ApplicationService;
import com.example.placement.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService jobs;
    private final ApplicationService applications;

    public JobController(JobService jobs, ApplicationService applications) {
        this.jobs = jobs;
        this.applications = applications;
    }

    @GetMapping
    public PageResponse<JobResponse> search(@RequestParam(required = false) String q,
                                            @RequestParam(required = false) String location,
                                            @RequestParam(required = false) String experience,
                                            @RequestParam(required = false) JobType jobType,
                                            @RequestParam(required = false) String skills,
                                            @RequestParam(required = false) Double minSalary,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return jobs.search(q, location, experience, jobType, skills, minSalary, page, size);
    }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @GetMapping("/mine")
    public List<JobResponse> mine(@AuthenticationPrincipal User u) {
        return u.getRole().name().equals("ADMIN") ? jobs.all() : jobs.mine(u);
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable Long id) { return jobs.get(id); }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@AuthenticationPrincipal User u, @Valid @RequestBody JobRequest r) { return jobs.create(u, r); }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @PutMapping("/{id}")
    public JobResponse update(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody JobRequest r) {
        return jobs.update(u, id, r);
    }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @DeleteMapping("/{id}")
    public JobResponse close(@AuthenticationPrincipal User u, @PathVariable Long id) { return jobs.close(u, id); }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @PatchMapping("/{id}/reopen")
    public JobResponse reopen(@AuthenticationPrincipal User u, @PathVariable Long id) { return jobs.reopen(u, id); }

    // ----- applications nested under a job -----
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/{id}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@AuthenticationPrincipal User u, @PathVariable Long id,
                                     @RequestBody(required = false) ApplyRequest r) {
        return applications.apply(u, id, r);
    }

    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    @GetMapping("/{id}/applications")
    public List<ApplicationResponse> applicants(@AuthenticationPrincipal User u, @PathVariable Long id) {
        return applications.forJob(u, id);
    }
}
