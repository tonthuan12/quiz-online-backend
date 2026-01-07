package com.quizserver.dto;

import lombok.Data;

import java.util.List;

@Data
public class TestDTO {

    private long id;

    private String title;

    private String description;

    private long time;

    private boolean isSubmitted;

    private long subjectId;

    private String difficulty;

    private boolean locked;

    private List<Long> missingPrerequisiteIds;

    private Long chapterId;

    // 🔥 THÊM DÒNG NÀY
    private List<Long> prerequisiteChapterIds;


}
