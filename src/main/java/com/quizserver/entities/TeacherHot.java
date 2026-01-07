package com.quizserver.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class TeacherHot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "teacher_id", unique = true)
    private User teacher;

    private long totalViews;    // tổng lượt xem (đổi int → long)
    private double avgRating;   // trung bình đánh giá sao
    private double score;       // điểm hot tổng hợp
}
