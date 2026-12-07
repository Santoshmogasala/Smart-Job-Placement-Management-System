package com.example.placement.repository;

import com.example.placement.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
    long countByRecruiterId(Long recruiterId);
}
