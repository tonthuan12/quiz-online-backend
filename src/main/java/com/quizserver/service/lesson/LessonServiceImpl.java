package com.quizserver.service.lesson;

import com.quizserver.dto.LessonProgressDTO;
import com.quizserver.entities.Chapter;
import com.quizserver.entities.Lesson;
import com.quizserver.entities.User;
import com.quizserver.enums.LessonStatus;
import com.quizserver.repository.ChapterRepository;
import com.quizserver.repository.LessonCompletionRepository;
import com.quizserver.repository.LessonRepository;
import com.quizserver.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LessonServiceImpl implements LessonService{
    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private  LessonCompletionRepository completionRepo;

    @Override
    public Lesson addLesson(Long teacherId, Long chapterId, Lesson lesson) {

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy giảng viên"));

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy chương"));

        lesson.setTeacher(teacher);
        lesson.setChapter(chapter);

        return lessonRepository.save(lesson);
    }


    @Override
    public List<Lesson> getLessonsByTeacher(Long teacherId) {
        return lessonRepository.findByTeacher_Id(teacherId);
    }

    @Override
    public List<Lesson> getAllLessons() {
        return lessonRepository.findByStatus(LessonStatus.APPROVED);
    }


    @Override
    public Lesson updateLesson(Long lessonId, Lesson lesson) {
        Lesson existing = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bài học có ID = " + lessonId));

        existing.setTitle(lesson.getTitle());
        existing.setDescription(lesson.getDescription());
        existing.setFileUrl(lesson.getFileUrl());
        existing.setFileType(lesson.getFileType());

        return lessonRepository.save(existing);
    }

    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bài học ID = " + id));
    }

    @Override
    public List<Lesson> getLessonsByChapter(Long chapterId) {
        return lessonRepository.findByChapter_IdAndStatusNotIn(
                chapterId,
                List.of(LessonStatus.REQUEST_DELETE, LessonStatus.DELETED)
        );
    }


    @Override
    public void deleteLesson(Long lessonId) {
        lessonRepository.deleteById(lessonId);
    }

    @Transactional
    public void increaseLessonView(Long lessonId) {
        int updated = lessonRepository.incrementViewCount(lessonId);
        if (updated == 0) {
            throw new EntityNotFoundException("Lesson not found: " + lessonId);
        }
    }

    @Override
    public List<Lesson> getLessonsBySubject(Long subjectId) {
        return lessonRepository.findByChapter_Subject_IdAndStatus(
                subjectId,
                LessonStatus.APPROVED
        );
    }

    @Override
    public List<LessonProgressDTO> getLessonProgressBySubject(
            Long subjectId,
            Long userId
    ) {
        List<Lesson> lessons =
                lessonRepository.findByChapter_Subject_Id(subjectId);

        List<Long> completedIds =
                completionRepo.findCompletedLessonIds(userId);

        return lessons.stream()
                .map(l -> new LessonProgressDTO(
                        l.getId(),
                        l.getTitle(),
                        l.getFileUrl(),
                        l.getViewCount(),
                        completedIds.contains(l.getId())
                ))
                .collect(Collectors.toList());
    }

    @Override
    public Lesson approveLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        lesson.setStatus(LessonStatus.APPROVED);
        return lessonRepository.save(lesson);
    }

    @Override
    public Lesson rejectLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        lesson.setStatus(LessonStatus.REJECTED);
        return lessonRepository.save(lesson);
    }

    @Override
    public List<Lesson> getLessonsByStatus(LessonStatus status) {
        return lessonRepository.findByStatus(status);
    }

    @Override
    public List<Lesson> getApprovedLessonsByChapter(Long chapterId) {
        return lessonRepository.findByChapter_IdAndStatus(
                chapterId,
                LessonStatus.APPROVED
        );
    }

    @Override
    public List<Lesson> getAllLessonsForAdmin() {
        // Admin thấy TẤT CẢ: PENDING + APPROVED + REJECTED
        return lessonRepository.findAll();
    }

    @Override
    public List<Lesson> getLessonsBySubjectAndTeacher(Long subjectId, Long teacherId) {
        return lessonRepository.findBySubjectAndTeacher(subjectId, teacherId);
    }

    public Lesson requestDeleteLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        // ❗ Chỉ cho yêu cầu gỡ khi đã được duyệt
        if (lesson.getStatus() != LessonStatus.APPROVED) {
            throw new RuntimeException("Chỉ có thể yêu cầu gỡ bài đã được duyệt");
        }

        lesson.setStatus(LessonStatus.REQUEST_DELETE);
        return lessonRepository.save(lesson);
    }

    // duyệt bài gỡ của giảng viên
    public Lesson approveDeleteLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        if (lesson.getStatus() != LessonStatus.REQUEST_DELETE) {
            throw new RuntimeException("Không phải yêu cầu gỡ");
        }

        lesson.setStatus(LessonStatus.DELETED); // 🔥 gỡ thật
        return lessonRepository.save(lesson);
    }

    public Lesson rejectDeleteLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found"));

        if (lesson.getStatus() != LessonStatus.REQUEST_DELETE) {
            throw new RuntimeException("Không phải yêu cầu gỡ");
        }

        lesson.setStatus(LessonStatus.APPROVED); // quay lại
        return lessonRepository.save(lesson);
    }



}
