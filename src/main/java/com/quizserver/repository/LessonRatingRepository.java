package com.quizserver.repository;

import com.quizserver.entities.LessonRating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRatingRepository extends JpaRepository<LessonRating, Long> {
    List<LessonRating> findByLessonId(Long lessonId);
    LessonRating findByLessonIdAndUserId(Long lessonId, Long userId);
}
