package com.quizserver.service.lesson;

import com.quizserver.dto.LessonDTO;
import com.quizserver.dto.LessonProgressDTO;
import com.quizserver.entities.Lesson;
import com.quizserver.entities.LessonRating;
import com.quizserver.enums.LessonStatus;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface LessonService {

    Lesson addLesson(Long teacherId, Long chapterId, Lesson lesson);

    List<Lesson> getLessonsByTeacher(Long teacherId);

    List<Lesson> getAllLessons();

    Lesson updateLesson(Long lessonId, Lesson lesson);

    Lesson getLessonById(Long id);

    List<Lesson> getLessonsByChapter(Long chapterId);

    void deleteLesson(Long lessonId);

    void increaseLessonView(Long lessonId);

    List<Lesson> getLessonsBySubject(Long subjectId);

    List<LessonProgressDTO> getLessonProgressBySubject(Long subjectId, Long userId);

    Lesson approveLesson(Long lessonId);

    Lesson rejectLesson(Long lessonId);

    List<Lesson> getLessonsByStatus(LessonStatus status);

    List<Lesson> getApprovedLessonsByChapter(Long chapterId);

    public List<Lesson> getAllLessonsForAdmin();

    List<Lesson> getLessonsBySubjectAndTeacher(Long subjectId, Long teacherId);

    Lesson requestDeleteLesson(Long lessonId);

    Lesson approveDeleteLesson(Long lessonId);

    Lesson rejectDeleteLesson(Long lessonId);





}
