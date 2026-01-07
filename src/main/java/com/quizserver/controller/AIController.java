package com.quizserver.controller;

import com.quizserver.entities.GenerateRequest;
import com.quizserver.entities.Question;
import com.quizserver.repository.QuestionRepository;
import com.quizserver.service.test.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin("*")
public class AIController {

    @Autowired
    private OpenAIService openAIService;

    @Autowired
    private QuestionRepository questionRepository;

    @PostMapping("/generate")
    public List<Question> generateQuestion(@RequestBody GenerateRequest request) {
        String topic = request.getTopic();
        Integer count = request.getCount();

        if (topic == null || topic.isEmpty()) {
            throw new IllegalArgumentException("Bạn cần gửi topic");
        }

        if (count == null || count <= 0) {
            throw new IllegalArgumentException("Count phải là số nguyên lớn hơn 0");
        }

        System.out.println("Received topic: " + topic + ", count: " + count);

        return openAIService.generateQuestion(topic, count);
    }

}
