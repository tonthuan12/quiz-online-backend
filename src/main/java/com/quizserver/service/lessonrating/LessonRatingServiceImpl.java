package com.quizserver.service.lessonrating;


import com.quizserver.entities.Lesson;
import com.quizserver.entities.LessonRating;
import com.quizserver.entities.User;
import com.quizserver.repository.LessonRatingRepository;
import com.quizserver.repository.LessonRepository;
import com.quizserver.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LessonRatingServiceImpl implements LessonRatingService {
    @Autowired
    private LessonRatingRepository ratingRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public LessonRating addRating(Long lessonId, Long userId, int stars, String comment) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LessonRating rating = ratingRepository.findByLessonIdAndUserId(lessonId, userId);
        if (rating != null) {
            rating.setStars(stars);
            rating.setComment(comment);
        } else {
            rating = new LessonRating();
            rating.setLesson(lesson);
            rating.setUser(user);
            rating.setStars(stars);
            rating.setComment(comment);
        }
        return ratingRepository.save(rating);
    }

    @Override
    public List<LessonRating> getRatingsByLesson(Long lessonId) {
        return ratingRepository.findByLessonId(lessonId);
    }

    @Override
    public LessonRating getUserRating(Long lessonId, Long userId) {
        return ratingRepository.findByLessonIdAndUserId(lessonId, userId);
    }
}