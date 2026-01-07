package com.quizserver.dto;

import lombok.Data;

@Data
public class AssignSubjectRequest {
    private Long teacherId;
    private Long subjectId;
}
