package com.quizserver.controller;

import com.quizserver.dto.AnswerDetailDTO;
import com.quizserver.dto.QuestionDTO;
import com.quizserver.dto.SubmitTestDTO;
import com.quizserver.dto.TestDTO;
import com.quizserver.entities.AnswerDetail;
import com.quizserver.entities.Lesson;
import com.quizserver.entities.Test;
import com.quizserver.enums.LessonStatus;
import com.quizserver.repository.AnswerDetailRepository;
import com.quizserver.repository.ChapterRepository;
import com.quizserver.repository.TestRepository;
import com.quizserver.repository.TestResultRepository;
import com.quizserver.service.test.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/test")
@CrossOrigin("*")
public class TestController {

    @Autowired
    private TestService testService;

    @Autowired
    private AnswerDetailRepository answerDetailRepository;


    @Autowired
    private TestRepository testRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private ChapterRepository chapterRepository;



    @PostMapping
    public ResponseEntity<?> createTest(@RequestBody TestDTO dto){
        try{
            return new ResponseEntity<>(testService.createTest(dto), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/question")
    public ResponseEntity<?> addQuestion(@RequestBody QuestionDTO dto){
        try{
            return new ResponseEntity<>(testService.addQuestionInTest(dto), HttpStatus.CREATED);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/questions")
    public ResponseEntity<?> addMultipleQuestions(@RequestBody List<QuestionDTO> dto){
        try{
            return new ResponseEntity<>(dto.stream().map(testService::addQuestionInTest).collect(Collectors.toList()), HttpStatus.CREATED);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


//    @GetMapping("/all")
//    public ResponseEntity<?> getAllTests(){
//        try{
//            return new ResponseEntity<>(testService.getAllTests(), HttpStatus.OK);
//        } catch (Exception e){
//            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
//        }
//    }

    @GetMapping("/all")
    public List<TestDTO> getAllTestsForUser(@RequestParam Long userId) {
        return testRepository.findAll()
                .stream()
                .map(Test::getDto)
                .toList();
    }



    @GetMapping("/{id}")
    public ResponseEntity<?> getAllQuestions(
            @PathVariable Long id,
            @RequestParam(required = false) Long userId) {

        Test test = testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test not found"));

        Lesson lesson = test.getLesson(); // 🔥 test gắn với lesson

        if (lesson != null && lesson.getStatus() != LessonStatus.APPROVED) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Bài giảng chưa được admin duyệt");
        }

        if (userId == null) userId = 1L;

        return ResponseEntity.ok(
                testService.getAllQuestionsByTest(id, userId)
        );
    }




    @PostMapping("/submit-test")
    public ResponseEntity<?> submitTest(@RequestBody SubmitTestDTO dto){
        try{
            return new ResponseEntity<>(testService.submitTest(dto), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/test-result")
    public ResponseEntity<?> getAllTestResults(){
        try{
            return new ResponseEntity<>(testService.getAllTestResults(), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/test-result/{id}")
    public ResponseEntity<?> getAllTestResultsofUser(@PathVariable Long id){
        try{
            return new ResponseEntity<>(testService.getAllTestResultsofUser(id), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    //trùng tên đề thi
    @GetMapping("/check-exist")
    public ResponseEntity<?> checkTestExist(@RequestParam String title) {
        try {
            if (title == null || title.trim().isEmpty()) {
                return new ResponseEntity<>("Tên bài thi không được để trống.", HttpStatus.BAD_REQUEST);
            }

            boolean exists = testService.checkTestExist(title.trim());
            return new ResponseEntity<>(exists, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }



    // xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        testService.deleteTest(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/question/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id){
        testService.deleteQuestion(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/question/{id}")
    public ResponseEntity<QuestionDTO> updateQuestion(
            @PathVariable Long id,
            @RequestBody QuestionDTO dto) {

        QuestionDTO updated = testService.updateQuestion(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/answer-details/{testResultId}")
    public ResponseEntity<?> getAnswerDetailsByTestResult(@PathVariable Long testResultId) {
        try {
            List<AnswerDetail> details = answerDetailRepository.findAllByTestResult_Id(testResultId);

            List<AnswerDetailDTO> result = details.stream().map(detail -> {
                AnswerDetailDTO dto = new AnswerDetailDTO();
                dto.setQuestionText(detail.getQuestion().getQuestionText());
                dto.setOptionA(detail.getQuestion().getOptionA());
                dto.setOptionB(detail.getQuestion().getOptionB());
                dto.setOptionC(detail.getQuestion().getOptionC());
                dto.setOptionD(detail.getQuestion().getOptionD());
                dto.setCorrectOption(detail.getQuestion().getCorrectOption());
                dto.setSelectedOption(detail.getSelectedOption());
                return dto;
            }).collect(Collectors.toList());

            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/user-tests/{userId}")
    public ResponseEntity<?> getAllTestsForCurrentUser(@PathVariable Long userId) {
        return ResponseEntity.ok(testService.getAllTestsForUser(userId));
    }



    @GetMapping("/user/{userId}")
    public List<TestDTO> getTestsForUser(@PathVariable Long userId) {
        return testService.getAllTestsForUser(userId);
    }

    //tìm kiếm
    @GetMapping("/search")
    public ResponseEntity<?> searchTests(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long subjectId) {
        try {
            return new ResponseEntity<>(testService.searchTests(title, subjectId), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

//    @PostMapping("/import-questions/{testId}")
//    public ResponseEntity<?> importQuestions(
//            @PathVariable Long testId,
//            @RequestParam("file") MultipartFile file) {
//        try {
//            return new ResponseEntity<>(testService.importQuestions(testId, file), HttpStatus.OK);
//        } catch (Exception e) {
//            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
//        }
//    }

    @PostMapping("/import-questions/{testId}")
    public ResponseEntity<?> importQuestions(
            @PathVariable Long testId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "count", required = false, defaultValue = "0") int count
    ) {
        try {
            return new ResponseEntity<>(
                    testService.importQuestions(testId, file, count),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/admin/all")
    public List<TestDTO> getAllTestsForAdmin() {
        return testRepository.findByLessonIsNull()
                .stream()
                .map(Test::getDto)
                .toList();
    }

    @GetMapping("/admin/questions/{id}")
    public ResponseEntity<?> getAllQuestionsForAdmin(@PathVariable Long id) {
        return ResponseEntity.ok(
                testService.getAllQuestionsByTestForAdmin(id)
        );
    }
}
