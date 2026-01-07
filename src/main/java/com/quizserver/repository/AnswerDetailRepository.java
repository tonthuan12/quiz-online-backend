package com.quizserver.repository;

import com.quizserver.entities.AnswerDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerDetailRepository extends JpaRepository<AnswerDetail, Long> {
    List<AnswerDetail> findAllByTestResult_Id(Long testResultId);
    void deleteByQuestion_Id(Long questionId);

    void deleteByTestResult_Test_Id(Long testId);
}
