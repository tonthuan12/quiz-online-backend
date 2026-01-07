package com.quizserver.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SubjectDTO {

    private Long id;
    private String name;
    private List<ChapterDTO> chapters;
    private LocalDateTime createdAt;
}
