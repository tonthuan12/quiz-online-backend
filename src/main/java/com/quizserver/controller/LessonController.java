    package com.quizserver.controller;

    import com.fasterxml.jackson.core.type.TypeReference;
    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.quizserver.dto.LessonDTO;
    import com.quizserver.dto.LessonProgressDTO;
    import com.quizserver.dto.SubjectDTO;
    import com.quizserver.entities.*;
    import com.quizserver.enums.LessonStatus;
    import com.quizserver.repository.*;
    import com.quizserver.service.lesson.LessonCompletionService;
    import com.quizserver.service.lesson.LessonService;
    import jakarta.persistence.EntityNotFoundException;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.web.multipart.MultipartFile;

    import java.io.IOException;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.nio.file.StandardCopyOption;
    import java.util.List;
    import java.util.stream.Collectors;

    @RestController
    @RequestMapping("/api/lessons")
    @CrossOrigin("*")
    public class LessonController {

        @Autowired
        private LessonService lessonService;

        @Autowired
        private TestRepository testRepository;

        @Autowired
        private QuestionRepository questionRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private LessonCompletionRepository lessonCompletionRepository;

        @Autowired
        private LessonCompletionService lessonCompletionService;

        @Autowired
        private LessonRepository lessonRepository;


        // 🧩 Thêm bài học (có thể kèm test và danh sách câu hỏi)
        @PostMapping(value = "/add/{teacherId}/{chapterId}", consumes = {"multipart/form-data"})
        public Lesson addLesson(
                @PathVariable Long teacherId,
                @PathVariable Long chapterId,
                @RequestParam("title") String title,
                @RequestParam("description") String description,
                @RequestParam("file") MultipartFile file,
                @RequestParam(value = "questions", required = false) String questionsJson
        ) throws IOException {

            // 1️⃣ Lưu file
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get("uploads");
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 2️⃣ Tạo Lesson
            Lesson lesson = new Lesson();
            lesson.setTitle(title);
            lesson.setDescription(description);
            lesson.setFileUrl("/uploads/" + fileName);
            lesson.setFileType(file.getOriginalFilename().endsWith(".mp4") ? "video" : "slide");

            // 3️⃣ Nếu có danh sách câu hỏi thì tự tạo Test
            if (questionsJson != null && !questionsJson.isEmpty()) {
                ObjectMapper mapper = new ObjectMapper();
                List<Question> questions = mapper.readValue(questionsJson, new TypeReference<List<Question>>() {});

                Test test = new Test();
                test.setTitle("Bài kiểm tra cho: " + title);
                test.setDescription("Tự động tạo cùng bài giảng");
                test.setTime(300);


                // ✅ gán teacher tạo bài
                User teacher = userRepository.findById(teacherId)
                        .orElseThrow(() -> new EntityNotFoundException("Teacher not found"));
//                test.setCreatedBy(teacher);
                test.setSubmitted(false);

                Test savedTest = testRepository.save(test);

                for (Question q : questions) {
                    q.setTest(savedTest);
                }

                questionRepository.saveAll(questions);
                savedTest.setQuestions(questions);
                testRepository.save(savedTest);

                lesson.setTest(savedTest);
            }

            // 4️⃣ Lưu bài học vào DB (gắn teacherId + chapterId)
            return lessonService.addLesson(teacherId, chapterId, lesson);
        }


        // ➕ Thêm câu hỏi vào test của một bài học
        @PostMapping("/{lessonId}/questions")
        public Question addQuestionToLessonTest(@PathVariable Long lessonId, @RequestBody Question question) {
            Lesson lesson = lessonService.getLessonById(lessonId);

            if (lesson.getTest() == null) {
                throw new RuntimeException("❌ Bài học này chưa có test, hãy tạo test trước khi thêm câu hỏi!");
            }

            question.setTest(lesson.getTest());
            return questionRepository.save(question);
        }

        // 📖 Lấy tất cả bài học (cho người học)
        @GetMapping
        public List<Lesson> getAllLessons() {
            return lessonService.getAllLessons();
        }

        // 👨‍🏫 Xem bài học của giảng viên
        @GetMapping("/teacher/{teacherId}")
        public List<LessonDTO> getLessonsByTeacher(@PathVariable Long teacherId) {
            return lessonService.getLessonsByTeacher(teacherId)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        // 🔄 Cập nhật bài học
        @PutMapping(value = "/{lessonId}", consumes = {"multipart/form-data"})
        public Lesson updateLesson(
                @PathVariable Long lessonId,
                @RequestParam("title") String title,
                @RequestParam("description") String description,
                @RequestParam(value = "file", required = false) MultipartFile file
        ) throws IOException {

            Lesson existingLesson = lessonService.getLessonById(lessonId);
            existingLesson.setTitle(title);
            existingLesson.setDescription(description);

            if (file != null && !file.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path uploadPath = Paths.get("uploads");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                existingLesson.setFileUrl("/uploads/" + fileName);
                existingLesson.setFileType(file.getOriginalFilename().endsWith(".mp4") ? "video" : "slide");
            }

            return lessonService.updateLesson(lessonId, existingLesson);
        }

        // 🗑️ Xóa bài học
        @DeleteMapping("/{lessonId}")
        public void deleteLesson(@PathVariable Long lessonId) {
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

            lesson.setStatus(LessonStatus.DELETED);
            lessonRepository.save(lesson);
        }

        // 🧠 Lấy danh sách câu hỏi theo bài học
        @GetMapping("/{lessonId}/questions")
        public List<Question> getQuestionsByLesson(@PathVariable Long lessonId) {
            Lesson lesson = lessonService.getLessonById(lessonId);

            if (lesson.getTest() == null) {
                throw new RuntimeException("❌ Bài học này chưa có bài kiểm tra nào!");
            }

            return questionRepository.findByTest_IdAndDeletedFalse(
                    lesson.getTest().getId()
            );
        }

        @PostMapping("/{lessonId}/increase-view")
        public ResponseEntity<Long> increaseView(@PathVariable Long lessonId) {
            lessonService.increaseLessonView(lessonId);
            Lesson updated = lessonService.getLessonById(lessonId);
            return ResponseEntity.ok(updated.getViewCount());
        }

        @GetMapping("/subject/{subjectId}")
        public List<LessonDTO> getLessonsBySubject(
                @PathVariable Long subjectId,
                @RequestParam Long userId
        ) {
            return lessonService.getLessonsBySubject(subjectId)
                    .stream()
                    .map(lesson -> {
                        LessonDTO dto = lesson.getDto();

                        boolean completed =
                                lessonCompletionRepository
                                        .existsByUser_IdAndLesson_Id(userId, lesson.getId());

                        dto.setCompleted(completed);
                        return dto;
                    })
                    .collect(Collectors.toList());
        }

        @GetMapping("/teacher/{teacherId}/subjects")
        public ResponseEntity<List<SubjectDTO>> getSubjectsByTeacher(@PathVariable Long teacherId) {
            User teacher = userRepository.findById(teacherId)
                    .orElseThrow(() -> new EntityNotFoundException("Teacher not found"));

            List<SubjectDTO> dtos = teacher.getSubjects().stream()
                    .map(Subject::getDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(dtos);
        }

        @GetMapping("/chapter/{chapterId}")
        public List<LessonDTO> getLessonsByChapter(@PathVariable Long chapterId) {
            return lessonService.getLessonsByChapter(chapterId)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        @GetMapping("/subject/{subjectId}/progress")
        public List<LessonProgressDTO> getLessonProgress(
                @PathVariable Long subjectId,
                @RequestParam Long userId
        ) {
            return lessonService.getLessonProgressBySubject(subjectId, userId);
        }

        @PutMapping("/{lessonId}/approve")
        public Lesson approveLesson(@PathVariable Long lessonId) {
            return lessonService.approveLesson(lessonId);
        }

        @PutMapping("/{lessonId}/reject")
        public Lesson rejectLesson(@PathVariable Long lessonId) {
            return lessonService.rejectLesson(lessonId);
        }

        @GetMapping("/pending")
        public List<LessonDTO> getPendingLessons() {
            return lessonService.getLessonsByStatus(LessonStatus.PENDING)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        @GetMapping("/approved")
        public List<LessonDTO> getApprovedLessons() {
            return lessonService.getLessonsByStatus(LessonStatus.APPROVED)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        @GetMapping("/rejected")
        public List<LessonDTO> getRejectedLessons() {
            return lessonService.getLessonsByStatus(LessonStatus.REJECTED)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }


        @GetMapping("/chapter/{chapterId}/approved")
        public List<LessonDTO> getApprovedLessonsByChapter(@PathVariable Long chapterId) {
            return lessonService.getApprovedLessonsByChapter(chapterId)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        @GetMapping("/{lessonId}/user-view")
        public ResponseEntity<?> getLessonForUser(@PathVariable Long lessonId) {
            Lesson lesson = lessonService.getLessonById(lessonId);

            if (lesson.getStatus() != LessonStatus.APPROVED) {
                return ResponseEntity
                        .status(403)
                        .body("Bài giảng chưa được admin duyệt");
            }

            return ResponseEntity.ok(lesson.getDto());
        }

        @GetMapping("/admin/all")
        public List<LessonDTO> getAllLessonsForAdmin() {
            return lessonService.getAllLessonsForAdmin()
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        @GetMapping("/teacher/{teacherId}/subject/{subjectId}")
        public List<LessonDTO> getLessonsByTeacherAndSubject(
                @PathVariable Long teacherId,
                @PathVariable Long subjectId,
                @RequestParam Long userId
        ) {
            return lessonService
                    .getLessonsBySubjectAndTeacher(subjectId, teacherId)
                    .stream()
                    .map(lesson -> {
                        LessonDTO dto = lesson.getDto();

                        boolean completed =
                                lessonCompletionRepository
                                        .existsByUser_IdAndLesson_Id(userId, lesson.getId());

                        dto.setCompleted(completed);
                        return dto;
                    })
                    .collect(Collectors.toList());
        }


        @GetMapping("/request-delete")
        public List<LessonDTO> getRequestDeleteLessons() {
            return lessonService.getLessonsByStatus(LessonStatus.REQUEST_DELETE)
                    .stream()
                    .map(Lesson::getDto)
                    .collect(Collectors.toList());
        }

        @PutMapping("/{lessonId}/request-delete")
        public Lesson requestDeleteLesson(@PathVariable Long lessonId) {
            return lessonService.requestDeleteLesson(lessonId);
        }


    }

