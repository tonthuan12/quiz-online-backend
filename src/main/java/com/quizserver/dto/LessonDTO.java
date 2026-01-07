package com.quizserver.dto;

import com.quizserver.enums.LessonStatus;
import lombok.Data;

@Data
public class LessonDTO {
    private Long id;
    private String title;
    private String description;
    private String fileUrl;
    private String fileType; // slide / video
    private Long teacherId;
    private String teacherName;

    private Long chapterId;

    private Long testId;
    private Long viewCount;
    private boolean isCompleted;

    private LessonStatus status;
}
