package com.quizserver.controller;

import com.quizserver.entities.Lesson;
import com.quizserver.entities.Test;
import com.quizserver.repository.LessonRepository;
import com.quizserver.repository.TestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lesson-test")
@CrossOrigin("*")
public class LessonTestController {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private TestRepository testRepository;

    // 🎯 Tạo test nhỏ cho một bài học
    @PostMapping("/create/{lessonId}")
    public Test createLessonTest(@PathVariable Long lessonId, @RequestBody Test test) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học ID = " + lessonId));

        Test savedTest = testRepository.save(test);
        lesson.setTest(savedTest);
        lessonRepository.save(lesson);
        return savedTest;
    }

    // 📖 Lấy test của 1 bài học
    @GetMapping("/{lessonId}")
    public Test getLessonTest(@PathVariable Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học ID = " + lessonId));
        return lesson.getTest();
    }



}
