package com.quizserver.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionDTO {
    private long id;

    private String questionText;

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    private String correctOption;

    private int timePerQuestion;

    private Long testId;

    private List<String> hints;

}
