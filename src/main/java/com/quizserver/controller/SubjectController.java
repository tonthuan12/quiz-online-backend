package com.quizserver.controller;

import com.quizserver.dto.SubjectDTO;
import com.quizserver.entities.Subject;
import com.quizserver.repository.SubjectRepository;
import com.quizserver.service.subject.SubjectService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/api/subjects")
@CrossOrigin("*")
public class SubjectController {
    @Autowired
    private SubjectService subjectService;

    @Autowired
    private SubjectRepository subjectRepository;

    @PostMapping("/create")
    public ResponseEntity<SubjectDTO> create(@RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(subjectService.createSubject(dto));
    }

    @GetMapping
    public ResponseEntity<List<SubjectDTO>> getAll() {
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            subjectService.deleteSubject(id);
            return ResponseEntity.ok("Xoá môn học thành công");
        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(409)
                    .body(e.getMessage());
        }
    }


    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkExist(@RequestParam String name) {
        return ResponseEntity.ok(subjectService.checkSubjectExist(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectDTO> getSubjectDetail(@PathVariable Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy môn học"));

        return ResponseEntity.ok(subject.getDto());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subject> updateSubject(@PathVariable Long id, @RequestBody Subject subject) {
        Optional<Subject> existing = subjectRepository.findById(id);
        if (existing.isPresent()) {
            Subject s = existing.get();
            s.setName(subject.getName());
            subjectRepository.save(s);
            return ResponseEntity.ok(s);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<SubjectDTO>> getSubjectsByTeacher(
            @PathVariable Long teacherId) {
        return ResponseEntity.ok(subjectService.getSubjectsByTeacher(teacherId));
    }


}
