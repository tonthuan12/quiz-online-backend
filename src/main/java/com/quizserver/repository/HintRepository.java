package com.quizserver.repository;

import com.quizserver.entities.Hint;
import com.quizserver.entities.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HintRepository  extends JpaRepository<Hint, Long> {
    List<Hint> findByQuestion_Id(Long questionId);
}
