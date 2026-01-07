package com.quizserver.repository;

import com.quizserver.entities.TeacherHot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherHotRepository extends JpaRepository<TeacherHot, Long> {
    TeacherHot findByTeacherId(Long teacherId);
}
