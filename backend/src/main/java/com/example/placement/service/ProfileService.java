package com.example.placement.service;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final StudentProfileRepository students;
    private final RecruiterProfileRepository recruiters;

    public ProfileService(StudentProfileRepository students, RecruiterProfileRepository recruiters) {
        this.students = students;
        this.recruiters = recruiters;
    }

    @Transactional(readOnly = true)
    public StudentProfileDto getStudent(User u) {
        return StudentProfileDto.from(students.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("Profile")));
    }

    @Transactional
    public StudentProfileDto updateStudent(User u, StudentProfileDto d) {
        StudentProfile p = students.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("Profile"));
        p.setPhone(d.phone());
        p.setCollege(d.college());
        p.setDegree(d.degree());
        p.setGraduationYear(d.graduationYear());
        p.setSkills(d.skills());
        p.setResumePath(d.resumePath());
        return StudentProfileDto.from(p);
    }

    @Transactional(readOnly = true)
    public RecruiterProfileDto getRecruiter(User u) {
        return RecruiterProfileDto.from(recruiters.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("Profile")));
    }

    @Transactional
    public RecruiterProfileDto updateRecruiter(User u, RecruiterProfileDto d) {
        RecruiterProfile p = recruiters.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("Profile"));
        p.setCompanyName(d.companyName());
        p.setContactPhone(d.contactPhone());
        return RecruiterProfileDto.from(p);
    }
}
