package com.example.placement.repository;

import com.example.placement.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationStudentIdOrderByScheduledAtAsc(Long studentId);
    List<Interview> findByApplicationJobRecruiterIdOrderByScheduledAtAsc(Long recruiterId);
    long countByApplicationStudentId(Long studentId);
    long countByApplicationJobRecruiterId(Long recruiterId);
}
