package com.quizserver.repository;

import com.quizserver.entities.LessonCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonCompletionRepository extends JpaRepository<LessonCompletion, Long> {
    boolean existsByUser_IdAndLesson_Id(Long userId, Long lessonId);

    // ✅ DÙNG CHO PROGRESS THEO SUBJECT
    @Query("""
        select lc.lesson.id
        from LessonCompletion lc
        where lc.user.id = :userId
    """)
    List<Long> findCompletedLessonIds(
            @Param("userId") Long userId
    );

    // ✅ DÙNG CHO COMPLETE CHAPTER
    @Query("""
        select lc.lesson.id
        from LessonCompletion lc
        where lc.user.id = :userId
          and lc.lesson.chapter.id = :chapterId
    """)
    List<Long> findCompletedLessonIdsInChapter(
            @Param("userId") Long userId,
            @Param("chapterId") Long chapterId
    );

}
