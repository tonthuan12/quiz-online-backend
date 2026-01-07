package com.quizserver.entities;

import com.quizserver.dto.TestResultDTO;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class TestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int totalQuestions;

    private int correctAnswers;

    private double percentage;

    private boolean isSubmitted = false;

    @ManyToOne
    @JoinColumn(name = "test_id")
    private Test test;


    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public TestResultDTO getDto(){
        TestResultDTO dto = new TestResultDTO();

        dto.setId(id);
        dto.setTotalQuestions(totalQuestions);
        dto.setCorrectAnswers(correctAnswers);
        dto.setPercentage(percentage);
        dto.setSubmitted(isSubmitted);
        dto.setTestName(test.getTitle());
        dto.setUserName(user.getName());
        return dto;
    }
}
