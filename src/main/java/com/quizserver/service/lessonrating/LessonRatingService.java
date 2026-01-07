package com.quizserver.service.lessonrating;

import com.quizserver.entities.LessonRating;

import java.util.List;

public interface LessonRatingService {
    LessonRating addRating(Long lessonId, Long userId, int stars, String comment);
    List<LessonRating> getRatingsByLesson(Long lessonId);
    LessonRating getUserRating(Long lessonId, Long userId);
}
