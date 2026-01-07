package com.quizserver.service.test;

import com.quizserver.dto.*;
import com.quizserver.entities.*;
import com.quizserver.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TestServiceImpl implements TestService{
    @Autowired
    private TestRepository testRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AnswerDetailRepository answerDetailRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private ChapterCompletionRepository chapterCompletionRepository;


    public TestDTO createTest(TestDTO dto){
        Test test = new Test();
        test.setTitle(dto.getTitle());
        test.setDescription(dto.getDescription());
        test.setTime(dto.getTime());
        test.setDifficulty(dto.getDifficulty());

        // Môn học chính
        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy môn học"));
        test.setSubject(subject);

        // 🔹 Chương chính
        if (dto.getChapterId() != null) {
            Chapter chapter = chapterRepository.findById(dto.getChapterId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy chương"));
            test.setChapter(chapter);
        }

        if (dto.getPrerequisiteChapterIds() != null) {
            test.setPrerequisiteChapters(
                    chapterRepository.findAllById(dto.getPrerequisiteChapterIds())
            );
        }


        return testRepository.save(test).getDto();
    }



    public QuestionDTO addQuestionInTest(QuestionDTO dto){
        Optional<Test> optionalTest = testRepository.findById(dto.getTestId());
        if (optionalTest.isPresent()){
            Question question = new Question();

            question.setTest(optionalTest.get());
            question.setQuestionText(dto.getQuestionText());
            question.setOptionA(dto.getOptionA());
            question.setOptionB(dto.getOptionB());
            question.setOptionC(dto.getOptionC());
            question.setOptionD(dto.getOptionD());
            question.setCorrectOption(dto.getCorrectOption());
            question.setTimePerQuestion(dto.getTimePerQuestion());

            if (dto.getHints() != null) {
                for (String h : dto.getHints()) {
                    if (h == null || h.trim().isEmpty()) continue;

                    Hint hint = new Hint();
                    hint.setContent(h.trim());
                    hint.setQuestion(question);

                    question.getHints().add(hint);
                }
            }

            return questionRepository.save(question).getDto();
        }


        throw new EntityNotFoundException("Test not found");
    }

    public List<TestDTO> getAllTests(){
        return testRepository.findAll().stream()
                .map(Test::getDto)
                .collect(Collectors.toList());
    }

    public TestDetailsDTO getAllQuestionsByTest(Long testId, Long userId){
        Optional<Test> optionalTest = testRepository.findById(testId);
        TestDetailsDTO testDetailsDTO = new TestDetailsDTO();

        if (optionalTest.isPresent()){
            Test test = optionalTest.get();

            // ✅ CHẶN NẾU CHƯA HOÀN THÀNH CHƯƠNG YÊU CẦU
            for (Chapter chapter : test.getPrerequisiteChapters()) {
                if (!isChapterCompleted(chapter.getId(), userId)) {
                    throw new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Bạn phải hoàn thành chương trước"
                    );
                }
            }

            // chuẩn bị TestDTO (giữ nguyên)
            TestDTO testDTO = test.getDto();
            testDTO.setTime(test.getTime());

            // Lấy danh sách câu hỏi từ DB (DTO)
            List<QuestionDTO> questions =
                    questionRepository.findByTest_IdAndDeletedFalse(testId)
                            .stream()
                            .map(Question::getDto)
                            .collect(Collectors.toList());

            // nếu không có câu hỏi, trả luôn (tránh chia cho 0)
            if (questions.isEmpty()) {
                testDetailsDTO.setTestDTO(testDTO);
                testDetailsDTO.setQuestions(questions);
                return testDetailsDTO;
            }

            // 🔹 TÍNH thời gian động cho mỗi câu: tổng thời gian / số câu
            //    (chú ý: tổng thời gian trong Test.time là kiểu long; chuyển về int giây)
            int totalTime = (int) test.getTime(); // giả sử test.time lưu giây
            int numQuestions = questions.size();

            // tính base và phần dư (phân đều phần dư cho các câu đầu nếu muốn cân bằng)
            int base = totalTime / numQuestions;
            int extra = totalTime % numQuestions;

            // shuffle thứ tự câu mỗi lần gọi API (giữ như cũ)
            java.util.Collections.shuffle(questions);

            // gán timePerQuestion *trên DTO* (KHÔNG lưu vào DB)
            for (int i = 0; i < questions.size(); i++) {
                int timeForThisQuestion = base + (i < extra ? 1 : 0); // phân phần dư cho các câu đầu
                questions.get(i).setTimePerQuestion(timeForThisQuestion);
            }

            testDetailsDTO.setTestDTO(testDTO);
            testDetailsDTO.setQuestions(questions);
            return testDetailsDTO;
        }

        return testDetailsDTO;
    }

    private boolean isChapterCompleted(Long chapterId, Long userId) {
        return chapterCompletionRepository
                .existsByUserIdAndChapterId(userId, chapterId);
    }




    @Override
    public TestResultDTO submitTest(SubmitTestDTO request) {
        Test test = testRepository.findById(request.getTestId())
                .orElseThrow(() -> new EntityNotFoundException("Test not found"));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // ✅ CHẶN NẾU CHƯA HOÀN THÀNH CHƯƠNG YÊU CẦU
        for (Chapter chapter : test.getPrerequisiteChapters()) {
            if (!isChapterCompleted(chapter.getId(), user.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Chưa hoàn thành chương yêu cầu"
                );
            }
        }

        int correctAnswers = 0;

        // ✅ Đánh dấu test đã nộp và lưu vào DB
        //test.setSubmitted(true);
        testRepository.save(test);


        // Tạo kết quả bài thi
        TestResult testResult = new TestResult();
        testResult.setTest(test);
        testResult.setUser(user);
        testResult.setTotalQuestions(test.getQuestions().size());
        testResult.setSubmitted(true); // Nếu TestResult cũng có submitted

        // Lưu kết quả ban đầu để có ID cho AnswerDetail
        testResult = testResultRepository.save(testResult);

        Map<Long, String> responseMap = request.getResponses().stream()
                .collect(Collectors.toMap(QuestionResponse::getQuestionId, QuestionResponse::getSelectedOption));

        for (Question question : test.getQuestions()) {
            AnswerDetail detail = new AnswerDetail();
            detail.setTestResult(testResult);
            detail.setQuestion(question);

            String selectedOption = responseMap.get(question.getId());
            detail.setSelectedOption(selectedOption);

            answerDetailRepository.save(detail);

            if (selectedOption != null && selectedOption.equalsIgnoreCase(question.getCorrectOption())) {
                correctAnswers++;
            }
        }

        double percentage = ((double) correctAnswers / test.getQuestions().size()) * 100;
        testResult.setCorrectAnswers(correctAnswers);
        testResult.setPercentage(percentage);

        return testResultRepository.save(testResult).getDto();
    }

    private boolean isSubjectCompleted(Long subjectId, Long userId) {

        List<TestResult> completed = testResultRepository
                .findAllByUser_IdAndIsSubmittedTrue(userId);

        // nếu user đã hoàn tất bất kỳ bài thi nào của môn đó
        return completed.stream()
                .anyMatch(r -> r.getTest().getSubject().getId() == subjectId);
    }


    @Override
    public List<TestDTO> getAllTestsForUser(Long userId) {
        List<Test> allTests = testRepository.findAll();

        Set<Long> completedTestIds = testResultRepository.findAllByUser_IdAndIsSubmittedTrue(userId)
                .stream()
                .map(r -> r.getTest().getId())
                .collect(Collectors.toSet());

        return allTests.stream().map(test -> {

            TestDTO dto = test.getDto();

            dto.setSubmitted(completedTestIds.contains(test.getId()));

            List<Long> requiredChapters = test.getPrerequisiteChapters()
                    .stream().map(Chapter::getId).toList();

            List<Long> missing = requiredChapters.stream()
                    .filter(chId -> !isChapterCompleted(chId, userId))
                    .toList();

            dto.setLocked(!missing.isEmpty());
            dto.setMissingPrerequisiteIds(missing);

            return dto;
        }).toList();
    }






    public List<TestResultDTO> getAllTestResults(){
        return testResultRepository.findAll().stream().map(TestResult::getDto).collect(Collectors.toList());
    }

    public List<TestResultDTO> getAllTestResultsofUser(Long userId){
        return testResultRepository.findAllByUser_Id(userId).stream().map(TestResult::getDto).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void deleteTest(Long id) {
        if (!testRepository.existsById(id)) {
            return;
        }
        // 🔹 1. Xóa tất cả AnswerDetail liên quan tới Test này
        answerDetailRepository.deleteByTestResult_Test_Id(id);

        // 🔹 2. Xóa tất cả TestResult của Test này
        testResultRepository.deleteByTest_Id(id);

        // 🔹 3. Xóa tất cả Question của Test này
        questionRepository.deleteByTest_Id(id);

        // 🔹 4. Cuối cùng, xóa Test
        testRepository.deleteById(id);
    }
    @Override
    public boolean checkTestExist(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên bài thi không được để trống.");
        }
        return testRepository.existsByTitle(title.trim());
    }

    @Transactional
    @Override
    public void deleteQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy câu hỏi"));

        Long testId = question.getTest().getId();

        // 🔹 Xoá tất cả answer_detail liên quan đến câu hỏi trước
        answerDetailRepository.deleteByQuestion_Id(questionId);

        // 🔹 Sau đó mới xoá câu hỏi
        questionRepository.delete(question);

        // 🔹 Nếu không còn câu hỏi nào trong test -> xoá luôn test + dữ liệu liên quan
        long remainingQuestions = questionRepository.countByTest_Id(testId);
        if (remainingQuestions == 0) {
            answerDetailRepository.deleteByTestResult_Test_Id(testId);
            testResultRepository.deleteByTest_Id(testId);
            testRepository.deleteById(testId);
        }
    }




    @Override
    public QuestionDTO updateQuestion(Long questionId, QuestionDTO dto) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy câu hỏi"));

        question.setQuestionText(dto.getQuestionText());
        question.setOptionA(dto.getOptionA());
        question.setOptionB(dto.getOptionB());
        question.setOptionC(dto.getOptionC());
        question.setOptionD(dto.getOptionD());
        question.setCorrectOption(dto.getCorrectOption());

        // Xóa hint cũ
        question.getHints().clear();

        // Thêm lại hint
        if (dto.getHints() != null) {
            for (String content : dto.getHints()) {
                if (content == null || content.trim().isEmpty()) continue;
                Hint hint = new Hint();
                hint.setContent(content);
                hint.setQuestion(question);
                question.getHints().add(hint);
            }
        }

        return questionRepository.save(question).getDto();
    }



    // TestServiceImpl.java
    @Override
    public List<TestDTO> searchTests(String title, Long subjectId) {
        return testRepository.searchTests(title, subjectId)
                .stream()
                .map(Test::getDto)
                .collect(Collectors.toList());
    }

//    @Transactional
//    @Override
//    public String importQuestions(Long testId, MultipartFile file, int count) {
//
//        Test test = testRepository.findById(testId)
//                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bài thi"));
//
//        if (file == null || file.isEmpty()) {
//            throw new RuntimeException("File Excel rỗng");
//        }
//
//        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
//
//            Sheet sheet = workbook.getSheetAt(0);
//            List<Question> questions = new ArrayList<>();
//
//            boolean firstRow = true;
//            for (Row row : sheet) {
//                if (firstRow) {
//                    firstRow = false;
//                    continue;
//                }
//
//                if (row == null || row.getCell(0) == null ||
//                        getCellValue(row.getCell(0)).isEmpty()) {
//                    continue;
//                }
//
//                Question question = new Question();
//                question.setTest(test);
//                question.setQuestionText(getCellValue(row.getCell(0)));
//                question.setOptionA(getCellValue(row.getCell(1)));
//                question.setOptionB(getCellValue(row.getCell(2)));
//                question.setOptionC(getCellValue(row.getCell(3)));
//                question.setOptionD(getCellValue(row.getCell(4)));
//                question.setCorrectOption(getCellValue(row.getCell(5)).trim().toUpperCase());
//                question.setTimePerQuestion(30);
//
//                questions.add(question);
//            }
//
//            // RANDOM
//            Collections.shuffle(questions);
//
//            // LIMIT
//            if (count > 0 && count < questions.size()) {
//                questions = questions.subList(0, count);
//            }
//
//            questionRepository.saveAll(questions);
//
//            return "Đã import thành công " + questions.size() + " câu hỏi!";
//
//        } catch (Exception e) {
//            throw new RuntimeException("Lỗi đọc file Excel: " + e.getMessage(), e);
//        }
//
//    }

    @Transactional
    @Override
    public String importQuestions(Long testId, MultipartFile file, int count) {

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bài thi"));

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);
            List<Question> questions = new ArrayList<>();

            boolean firstRow = true;
            for (Row row : sheet) {
                if (firstRow) {
                    firstRow = false;
                    continue;
                }

                if (row == null || row.getCell(0) == null ||
                        getCellValue(row.getCell(0)).isEmpty()) {
                    continue;
                }

                Question question = new Question();
                question.setTest(test);
                question.setQuestionText(getCellValue(row.getCell(0)));
                question.setOptionA(getCellValue(row.getCell(1)));
                question.setOptionB(getCellValue(row.getCell(2)));
                question.setOptionC(getCellValue(row.getCell(3)));
                question.setOptionD(getCellValue(row.getCell(4)));

                String correct = getCellValue(row.getCell(5)).trim().toUpperCase();
                question.setCorrectOption(correct);
                question.setTimePerQuestion(30);

                // ✅ HINT
                Cell hintCellObj = row.getCell(7, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);

                if (hintCellObj != null) {
                    String hintCell = getCellValue(hintCellObj);

                    if (hintCell != null && !hintCell.trim().isEmpty()) {
                        String[] hintArr = hintCell.split("\\|");

                        for (String h : hintArr) {
                            if (h.trim().isEmpty()) continue;

                            Hint hint = new Hint();
                            hint.setContent(h.trim());
                            hint.setQuestion(question);
                            question.getHints().add(hint);
                        }
                    }
                }


                questions.add(question);
            }

            // RANDOM
            Collections.shuffle(questions);

            if (count > 0 && count < questions.size()) {
                questions = questions.subList(0, count);
            }

            // ✅ SAVE TỪNG QUESTION (QUAN TRỌNG)
            for (Question q : questions) {
                questionRepository.save(q);
            }

            return "Đã import thành công " + questions.size() + " câu hỏi!";
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file Excel: " + e.getMessage(), e);
        }
    }




    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue();
        else if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((int) cell.getNumericCellValue());
        else return "";
    }


//    @Override
//    public List<TestDTO> getUserTests(Long userId) {
//
//        // 1️⃣ Lấy tất cả chapter user đã hoàn thành
//        List<Long> completedChapterIds =
//                chapterCompletionRepository.findCompletedChapterIds(userId);
//
//        // 2️⃣ Lấy toàn bộ test
//        List<Test> tests = testRepository.findAll();
//
//
//        return tests.stream().map(test -> {
//
//            TestDTO dto = test.getDto();
//
//            // 3️⃣ Lấy môn học của test
//            Subject subject = test.getSubject();
//
//            // ❌ Test không thuộc môn → khóa
//            if (subject == null) {
//                dto.setLocked(true);
//                dto.setMissingPrerequisiteIds(List.of());
//                return dto;
//            }
//
//            // 4️⃣ Lấy tất cả chapter của môn học
//            List<Long> subjectChapterIds = subject.getChapters()
//                    .stream()
//                    .map(Chapter::getId)
//                    .toList();
//
//            // ❌ Môn chưa có chương → cho mở
//            if (subjectChapterIds.isEmpty()) {
//                dto.setLocked(false);
//                dto.setMissingPrerequisiteIds(List.of());
//                return dto;
//            }
//
//            // 5️⃣ Tìm các chapter còn thiếu
//            List<Long> missingChapterIds = subjectChapterIds.stream()
//                    .filter(id -> !completedChapterIds.contains(id))
//                    .toList();
//
//            // 6️⃣ Set trạng thái
//            dto.setLocked(!missingChapterIds.isEmpty());
//            dto.setMissingPrerequisiteIds(missingChapterIds);
//
//            return dto;
//
//        }).toList();
//    }

//    @Override
//    public TestDTO getAllQuestionsByTestForAdmin(Long testId) {
//        Test test = testRepository.findById(testId)
//                .orElseThrow(() -> new RuntimeException("Test not found"));
//
//        // ❌ KHÔNG kiểm tra lesson APPROVED
//        // ADMIN xem được tất cả
//        return test.getDto();
//    }

    @Override
    public TestDetailsDTO getAllQuestionsByTestForAdmin(Long testId) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found"));

        TestDetailsDTO dto = new TestDetailsDTO();
        dto.setTestDTO(test.getDto());

        dto.setQuestions(
                questionRepository
                        .findByTest_IdAndDeletedFalse(testId)
                        .stream()
                        .map(Question::getDto)
                        .toList()
        );

        return dto;
    }

}
