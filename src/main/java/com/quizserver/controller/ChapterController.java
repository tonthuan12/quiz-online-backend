package com.quizserver.controller;

import com.quizserver.dto.ChapterDTO;
import com.quizserver.service.chapter.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chapters")
@CrossOrigin("*")
public class ChapterController {
    @Autowired
    private ChapterService chapterService;

    @PostMapping
    public ChapterDTO createChapter(@RequestBody ChapterDTO dto) {
        return chapterService.createChapter(dto);
    }

    @PutMapping("/{id}")
    public ChapterDTO updateChapter(@PathVariable Long id, @RequestBody ChapterDTO dto) {
        return chapterService.updateChapter(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChapter(@PathVariable Long id) {
        try {
            chapterService.deleteChapter(id);
            return ResponseEntity.ok("Xoá chương thành công");
        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(409)
                    .body(e.getMessage());
        }
    }


    @GetMapping("/{id}")
    public ChapterDTO getChapter(@PathVariable Long id) {
        return chapterService.getChapterById(id);
    }

    @GetMapping
    public List<ChapterDTO> getAllChapters() {
        return chapterService.getAllChapters();
    }

    // ⬇ API lấy chapter theo subject
    @GetMapping("/subject/{subjectId}")
    public List<ChapterDTO> getChaptersBySubject(@PathVariable Long subjectId) {
        return chapterService.getChaptersBySubject(subjectId);
    }

    @PostMapping("/chapter/complete")
    public ResponseEntity<?> completeChapter(
            @RequestParam Long userId,
            @RequestParam Long chapterId
    ) {
        chapterService.completeChapter(userId, chapterId);
        return ResponseEntity.ok().build();
    }

}
