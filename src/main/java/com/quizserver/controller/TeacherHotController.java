package com.quizserver.controller;

import com.quizserver.entities.TeacherHot;
import com.quizserver.service.teacherhot.TeacherHotServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacherhot")
@CrossOrigin("*")
public class TeacherHotController {

    @Autowired
    private TeacherHotServiceImpl teacherHotService;

    // Lấy danh sách giáo viên hot
    @GetMapping("/hot-teachers")
    public ResponseEntity<?> getHotTeachers() {
        try {
            return ResponseEntity.ok(teacherHotService.getHotTeachersDto());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi khi lấy danh sách giảng viên hot");
        }
    }

    // Cập nhật danh sách giáo viên hot
    @PutMapping("/hot-teachers/update")
    public ResponseEntity<?> updateHotTeachers() {
        try {
            List<TeacherHot> updatedList = teacherHotService.updateAllHotTeachers();
            return ResponseEntity.ok(updatedList);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi khi cập nhật danh sách giảng viên hot");
        }
    }
}
