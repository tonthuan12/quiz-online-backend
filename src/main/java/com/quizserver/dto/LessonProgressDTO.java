package com.quizserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LessonProgressDTO {
    private Long id;
    private String title;
    private String fileUrl;
    private Long viewCount;
    private boolean isCompleted;
}
