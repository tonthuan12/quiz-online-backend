package com.quizserver.controller;

import com.quizserver.dto.AssignSubjectRequest;
import com.quizserver.service.teacher.TeacherServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    @Autowired
    private TeacherServiceImpl teacherService;

    @PostMapping("/assign-subject")
    public ResponseEntity<?> assignSubject(@RequestBody AssignSubjectRequest request) {

        try {
            String message = teacherService.assignSubjectToTeacher(
                    request.getTeacherId(),
                    request.getSubjectId()
            );

            return ResponseEntity.ok(message);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
