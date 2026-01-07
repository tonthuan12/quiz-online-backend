package com.quizserver.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class LessonRating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int stars; // 1 → 5

    private String comment; // optional, nếu muốn

    @ManyToOne
    @JoinColumn(name = "lesson_id")
    private Lesson lesson;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
