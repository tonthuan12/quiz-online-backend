package com.quizserver.controller;
import com.quizserver.entities.Lesson;
import com.quizserver.enums.LessonStatus;
import com.quizserver.repository.LessonRepository;
import com.quizserver.service.lesson.LessonService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/lessons")
@CrossOrigin("*")
public class AdminLessonController {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonService lessonService;

    // 🔹 Admin xem danh sách bài giảng chờ duyệt
    @GetMapping("/pending")
    public List<Lesson> getPendingLessons() {
        return lessonRepository.findAll()
                .stream()
                .filter(l -> l.getStatus() == LessonStatus.PENDING)
                .toList();
    }

    // 🔹 Admin duyệt bài giảng
    @PutMapping("/{lessonId}/approve")
    public Lesson approveLesson(@PathVariable Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        lesson.setStatus(LessonStatus.APPROVED);
        return lessonRepository.save(lesson);
    }

    // 🔹 Admin từ chối bài giảng
    @PutMapping("/{lessonId}/reject")
    public Lesson rejectLesson(@PathVariable Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        lesson.setStatus(LessonStatus.REJECTED);
        return lessonRepository.save(lesson);
    }

    @PutMapping("/{lessonId}/approve-delete")
    public Lesson approveDelete(@PathVariable Long lessonId) {
        return lessonService.approveDeleteLesson(lessonId);
    }

    @PutMapping("/{lessonId}/reject-delete")
    public Lesson rejectDelete(@PathVariable Long lessonId) {
        return lessonService.rejectDeleteLesson(lessonId);
    }

}
