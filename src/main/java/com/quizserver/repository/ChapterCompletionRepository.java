package com.quizserver.repository;

import com.quizserver.entities.ChapterCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChapterCompletionRepository extends JpaRepository<ChapterCompletion, Long> {
    boolean existsByUserIdAndChapterId(Long userId, Long chapterId);

    @Query("""
        select cc.chapter.id
        from ChapterCompletion cc
        where cc.user.id = :userId
    """)
    List<Long> findCompletedChapterIds(@Param("userId") Long userId);

    long countByChapterId(Long chapterId);

}
