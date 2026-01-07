package com.quizserver.dto;

import lombok.Data;

@Data
public class ChapterDTO {
    private Long id;
    private String title;
    private String description;
    private Integer orderIndex;
    private Long subjectId;
}
