package com.quizserver.service.test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizserver.entities.Question;
import com.quizserver.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OpenAIService {

    @Value("${openai.api.key}")
    private String apiKey;

    @Autowired
    private QuestionRepository questionRepository;

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    public List<Question> generateQuestion(String topic, int count) {
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();

        List<Question> questions = generateBatch(restTemplate, topic, count);

        // Lọc các câu hợp lệ
        questions.removeIf(q ->
                q.getQuestionText() == null ||
                        q.getOptionA() == null ||
                        q.getOptionB() == null ||
                        q.getOptionC() == null ||
                        q.getOptionD() == null ||
                        q.getCorrectOption() == null
        );

        // Nếu AI trả nhiều hơn count → cắt bớt
        if (questions.size() > count) {
            questions = questions.subList(0, count);
        }

        // Lưu vào DB
        questionRepository.saveAll(questions);

        System.out.println("Generated " + questions.size() + " questions from AI");

        return questions;
    }


    private List<Question> generateBatch(RestTemplate restTemplate, String topic, int count) {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-4o-mini");
        body.put("messages", Arrays.asList(
                Map.of("role", "system", "content",
                        "Bạn là AI chuyên tạo câu hỏi trắc nghiệm. Trả đúng số lượng câu hỏi yêu cầu."),
                Map.of("role", "user", "content",
                        "Tạo CHÍNH XÁC " + count + " câu hỏi trắc nghiệm ngắn gọn về chủ đề: \"" + topic + "\". " +
                                "Mỗi câu hỏi gồm: questionText, optionA, optionB, optionC, optionD, correctOption. " +
                                "Chỉ trả về JSON array, KHÔNG có text thừa hay object lồng 'dto'.")
        ));
        body.put("max_tokens", 6000);
        body.put("temperature", 0.7);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    OPENAI_URL, HttpMethod.POST, entity, Map.class
            );

            Map<String, Object> responseBody = response.getBody();
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = message.get("content").toString();

            int start = content.indexOf("[");
            int end = content.lastIndexOf("]");
            if (start == -1 || end == -1) return new ArrayList<>();

            String jsonArray = content.substring(start, end + 1);
            JsonNode arrayNode = mapper.readTree(jsonArray);
            List<Question> questions = new ArrayList<>();

            for (JsonNode node : arrayNode) {
                Question q = new Question();
                q.setQuestionText(node.path("questionText").asText(null));
                q.setOptionA(node.path("optionA").asText(null));
                q.setOptionB(node.path("optionB").asText(null));
                q.setOptionC(node.path("optionC").asText(null));
                q.setOptionD(node.path("optionD").asText(null));
                q.setCorrectOption(node.path("correctOption").asText(null));
                questions.add(q);
            }

            return questions;

        } catch (Exception e) {
            System.err.println("⚠️ Lỗi parse JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
