package com.quizserver.controller;

import com.quizserver.entities.LessonRating;
import com.quizserver.service.lessonrating.LessonRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@CrossOrigin("*")
public class LessonRatingController {
    @Autowired
    private LessonRatingService ratingService;

    // Gửi đánh giá
    @PostMapping("/{lessonId}/rate")
    public LessonRating rateLesson(
            @PathVariable Long lessonId,
            @RequestParam Long userId,
            @RequestParam int stars,
            @RequestParam(required = false) String comment) {

        return ratingService.addRating(lessonId, userId, stars, comment);
    }

    // Lấy đánh giá của bài giảng
    @GetMapping("/{lessonId}/ratings")
    public List<LessonRating> getLessonRatings(@PathVariable Long lessonId) {
        return ratingService.getRatingsByLesson(lessonId);
    }

    @GetMapping("/{lessonId}/user-rating")
    public Integer getUserRating(
            @PathVariable Long lessonId,
            @RequestParam Long userId
    ) {
        LessonRating rating =
                ratingService.getUserRating(lessonId, userId);

        return rating != null ? rating.getStars() : 0;
    }



}
