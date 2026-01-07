package com.quizserver.repository;

import com.quizserver.entities.Lesson;
import com.quizserver.enums.LessonStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @Modifying
    @Transactional
    @Query("""
       UPDATE Lesson l 
       SET l.viewCount = l.viewCount + 1
       WHERE l.id = :lessonId
    """)
    int incrementViewCount(@Param("lessonId") Long lessonId);

    List<Lesson> findByTeacher_Id(Long teacherId);

    List<Lesson> findByChapter_Id(Long chapterId);

    @Query("""
    SELECT l FROM Lesson l
    WHERE l.chapter.subject.id = :subjectId
""")
    List<Lesson> findBySubjectId(@Param("subjectId") Long subjectId);

    List<Lesson> findByChapter_Subject_Id(Long subjectId);

    List<Lesson> findByStatus(LessonStatus status);

    List<Lesson> findByChapter_IdAndStatus(Long chapterId, LessonStatus status);

    List<Lesson> findByChapter_Subject_IdAndStatus(Long subjectId, LessonStatus status);

    @Query("""
    SELECT l FROM Lesson l
    WHERE l.chapter.subject.id = :subjectId
      AND l.teacher.id = :teacherId
      AND l.status = com.quizserver.enums.LessonStatus.APPROVED
""")
    List<Lesson> findBySubjectAndTeacher(
            @Param("subjectId") Long subjectId,
            @Param("teacherId") Long teacherId
    );

    List<Lesson> findByChapter_IdAndStatusNotIn(
            Long chapterId,
            List<LessonStatus> statuses
    );




}
