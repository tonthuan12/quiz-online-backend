package com.quizserver.dto;

import lombok.Data;

@Data
public class TeacherHotDTO {
    private Long id;
    private Long teacherId;
    private String name;
    private String avatarUrl;
    private String specialization;

    private long totalViews;     // tổng lượt xem tất cả bài học
    private double avgRating;    // trung bình đánh giá sao
    private double score;
}
