package com.quizserver.service.test;

import com.quizserver.dto.*;

import java.util.List;
//them vao
import com.quizserver.dto.SubmitTestDTO;
import com.quizserver.dto.TestResultDTO;
import com.quizserver.entities.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

public interface TestService {

    TestDTO createTest(TestDTO dto);

    QuestionDTO addQuestionInTest(QuestionDTO dto);

    List<TestDTO> getAllTests();

    public TestDetailsDTO getAllQuestionsByTest(Long testId, Long userId);

    TestResultDTO submitTest(SubmitTestDTO request);

    List<TestResultDTO> getAllTestResults();

    List<TestResultDTO> getAllTestResultsofUser(Long userId);

    void deleteTest(Long id);

    public boolean checkTestExist(String title);

    void deleteQuestion(Long questionId);

    QuestionDTO updateQuestion(Long questionId, QuestionDTO dto);

    List<TestDTO> getAllTestsForUser(Long userId);


    List<TestDTO> searchTests(String title, Long subjectId);

    //String importQuestions(Long testId, MultipartFile file);



    String importQuestions(Long testId, MultipartFile file, int count);

    TestDetailsDTO getAllQuestionsByTestForAdmin(Long testId);


}
