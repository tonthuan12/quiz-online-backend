package com.quizserver.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.quizserver.dto.QuestionDTO;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private long id;

    private String questionText;

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    private String correctOption;

    private int timePerQuestion;

    @Column(nullable = false)
    private boolean deleted = false;


    @ManyToOne
    @JoinColumn(name = "test_id")
    @JsonIgnore
    private Test test;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Hint> hints = new ArrayList<>();




    public QuestionDTO getDto(){
        QuestionDTO dto = new QuestionDTO();

        dto.setId(id);
        dto.setQuestionText(questionText);
        dto.setOptionA(optionA);
        dto.setOptionB(optionB);
        dto.setOptionC(optionC);
        dto.setOptionD(optionD);
        dto.setCorrectOption(correctOption);
        dto.setTimePerQuestion(timePerQuestion);



        // Convert Hint list → List<String>
        List<String> hintContents = hints != null ? hints.stream()
                .map(Hint::getContent)
                .toList() : new ArrayList<>();
        dto.setHints(hintContents);


        return dto;
    }

}
