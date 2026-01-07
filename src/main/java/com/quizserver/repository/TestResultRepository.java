package com.quizserver.repository;

import com.quizserver.entities.Test;
import com.quizserver.entities.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findAllByUser_Id(Long userId);
    void deleteByTest_Id(Long testId);
    List<TestResult> findAllByUser_IdAndIsSubmittedTrue(Long userId);

    List<TestResult> findByUserId(Long userId);


    long countByUser_IdAndIsSubmittedTrue(Long userId);
}
