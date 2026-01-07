package com.quizserver.repository;

import com.quizserver.entities.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    boolean existsByName(String name);
    Subject getSubjectById(Long id);

    @Query("""
    SELECT DISTINCT s
    FROM Subject s
    JOIN Chapter c ON c.subject.id = s.id
    JOIN Lesson l ON l.chapter.id = c.id
    WHERE l.teacher.id = :teacherId
""")
    List<Subject> findByTeacherId(@Param("teacherId") Long teacherId);
}
