package com.quizserver.controller;

import com.quizserver.dto.QuestionDTO;
import com.quizserver.entities.Hint;
import com.quizserver.service.hint.HintService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hint")
public class HintController {

    private final HintService hintService;

    public HintController(HintService hintService) {
        this.hintService = hintService;
    }

    // Thêm hint mới
    @PostMapping("/add/{questionId}")
    public QuestionDTO addHint(@PathVariable Long questionId, @RequestParam String content) {
        hintService.addHintToEntity(questionId, content);
        return hintService.getQuestion(questionId).getDto();
    }

    // Lấy tất cả hint của Question
    @GetMapping("/{questionId}")
    public QuestionDTO getQuestionHints(@PathVariable Long questionId) {
        return hintService.getQuestion(questionId).getDto();
    }

    // Xóa hint
    @DeleteMapping("/{hintId}/{questionId}")
    public QuestionDTO deleteHint(@PathVariable Long hintId, @PathVariable Long questionId) {
        hintService.deleteHint(hintId);
        return hintService.getQuestion(questionId).getDto();
    }
}
