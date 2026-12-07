package com.example.placement.service;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.RecruiterProfileRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobService {
    private final JobRepository jobs;
    private final RecruiterProfileRepository recruiters;

    public JobService(JobRepository jobs, RecruiterProfileRepository recruiters) {
        this.jobs = jobs;
        this.recruiters = recruiters;
    }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> search(String q, String location, String experience, JobType type,
                                            String skills, Double minSalary, int page, int size) {
        Specification<Job> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("status"), JobStatus.OPEN));
            p.add(cb.or(cb.isNull(root.get("lastDate")), cb.greaterThanOrEqualTo(root.<LocalDate>get("lastDate"), LocalDate.now())));
            if (has(q)) {
                String like = "%" + q.trim().toLowerCase() + "%";
                p.add(cb.or(cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("skills")), like),
                        cb.like(cb.lower(root.get("companyName")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (has(location)) p.add(cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            if (has(experience)) p.add(cb.equal(cb.lower(root.get("experienceLevel")), experience.trim().toLowerCase()));
            if (type != null) p.add(cb.equal(root.get("jobType"), type));
            if (has(skills)) p.add(cb.like(cb.lower(root.get("skills")), "%" + skills.trim().toLowerCase() + "%"));
            if (minSalary != null) p.add(cb.or(cb.isNull(root.get("salaryMax")), cb.greaterThanOrEqualTo(root.<Double>get("salaryMax"), minSalary)));
            return cb.and(p.toArray(new Predicate[0]));
        };
        Page<Job> result = jobs.findAll(spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt")));
        return new PageResponse<>(result.getContent().stream().map(JobResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    private static boolean has(String s) { return s != null && !s.isBlank(); }

    @Transactional(readOnly = true)
    public JobResponse get(Long id) { return JobResponse.from(find(id)); }

    @Transactional(readOnly = true)
    public List<JobResponse> mine(User recruiter) {
        return jobs.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId()).stream().map(JobResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> all() {
        return jobs.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream().map(JobResponse::from).toList();
    }

    @Transactional
    public JobResponse create(User recruiter, JobRequest r) {
        validateSalary(r);
        Job j = new Job();
        j.setRecruiter(recruiter);
        apply(j, r);
        if (!has(j.getCompanyName())) {
            recruiters.findByUserId(recruiter.getId()).ifPresent(rp -> j.setCompanyName(rp.getCompanyName()));
        }
        return JobResponse.from(jobs.save(j));
    }

    @Transactional
    public JobResponse update(User user, Long id, JobRequest r) {
        validateSalary(r);
        Job j = find(id);
        assertOwnerOrAdmin(user, j);
        apply(j, r);
        return JobResponse.from(j);
    }

    /** DELETE closes the job (soft delete) so existing applications stay intact. */
    @Transactional
    public JobResponse close(User user, Long id) {
        Job j = find(id);
        assertOwnerOrAdmin(user, j);
        j.setStatus(JobStatus.CLOSED);
        return JobResponse.from(j);
    }

    @Transactional
    public JobResponse reopen(User user, Long id) {
        Job j = find(id);
        assertOwnerOrAdmin(user, j);
        j.setStatus(JobStatus.OPEN);
        return JobResponse.from(j);
    }

    public Job find(Long id) { return jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job")); }

    public static void assertOwnerOrAdmin(User user, Job job) {
        if (user.getRole() != Role.ADMIN && !job.getRecruiter().getId().equals(user.getId()))
            throw ApiException.forbidden("You do not own this job");
    }

    private void validateSalary(JobRequest r) {
        if (r.salaryMin() != null && r.salaryMax() != null && r.salaryMin() > r.salaryMax())
            throw ApiException.badRequest("salaryMin cannot be greater than salaryMax");
    }

    private void apply(Job j, JobRequest r) {
        j.setTitle(r.title().trim());
        if (has(r.companyName())) j.setCompanyName(r.companyName().trim());
        j.setDescription(r.description());
        j.setLocation(r.location());
        j.setSalaryMin(r.salaryMin());
        j.setSalaryMax(r.salaryMax());
        j.setExperienceLevel(r.experienceLevel());
        if (r.jobType() != null) j.setJobType(r.jobType());
        j.setSkills(r.skills());
        j.setLastDate(r.lastDate());
    }
}
