package com.quizserver.repository;

import com.quizserver.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // 🔹 Cách 1: Dùng JPQL
    @Query("SELECT q FROM Question q LEFT JOIN FETCH q.hints WHERE q.id = :questionId")
    Question getQuestionWithHints(@Param("questionId") Long questionId);

    // 🔹 Cách 2: Dùng EntityGraph (ngắn gọn)
    // @EntityGraph(attributePaths = "hints")
    // Question getQuestionWithHints(Long questionId);

    // Các phương thức khác vẫn giữ nguyên
    @Query("SELECT q FROM Question q LEFT JOIN FETCH q.hints WHERE q.test.id = :testId")
    List<Question> findByTestIdFetchHints(Long testId);

    void deleteByTest_Id(Long testId);

    long countByTest_Id(Long testId);

    //List<Question> findByTestId(Long testId);

    List<Question> findByTest_IdAndDeletedFalse(Long testId);


}
