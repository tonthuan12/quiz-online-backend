package com.quizserver.repository;

import com.quizserver.entities.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface TestRepository extends JpaRepository<Test, Long> {
    boolean existsByTitle(String title);

    // 🔹 Tìm theo title chứa từ khoá (LIKE %keyword%)
    List<Test> findByTitleContainingIgnoreCase(String title);

    // 🔹 Tìm theo subjectId
    List<Test> findBySubject_Id(Long subjectId);

    // 🔹 Kết hợp cả 2 điều kiện (title + subjectId)
    @Query("SELECT t FROM Test t WHERE " +
            "(:title IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:subjectId IS NULL OR t.subject.id = :subjectId)")
    List<Test> searchTests(String title, Long subjectId);

    List<Test> findAllByPrerequisiteChapters_Id(Long chapterId);

    List<Test> findByChapter_Id(Long chapterId);

    List<Test> findByLessonIsNull();







}
