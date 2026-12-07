package com.example.placement.repository;

import com.example.placement.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface TestAttemptRepository extends JpaRepository<TestAttempt, Long> {
    List<TestAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);
    Optional<TestAttempt> findFirstByTestIdAndStudentIdAndStatus(Long testId, Long studentId, AttemptStatus status);
    long countByStudentIdAndStatus(Long studentId, AttemptStatus status);
}
