package com.quizserver.controller;

import com.quizserver.service.lesson.LessonCompletionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonCompletionController {
    private final LessonCompletionService service;

    @PostMapping("/{lessonId}/complete")
    public ResponseEntity<?> completeLesson(
            @PathVariable Long lessonId,
            @RequestParam Long userId
    ) {
        service.completeLesson(lessonId, userId);
        return ResponseEntity.ok().build();
    }
}
