package com.quizserver.repository;

import com.quizserver.entities.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findBySubjectId(Long subjectId);

    long countBySubjectId(Long subjectId);

}
