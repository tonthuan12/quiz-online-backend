package com.quizserver.dto;

import lombok.Data;

@Data
public class AnswerDetailDTO {
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption;
    private String selectedOption;
}
