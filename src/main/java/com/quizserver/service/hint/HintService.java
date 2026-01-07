package com.quizserver.service.hint;

import com.quizserver.entities.Hint;
import com.quizserver.entities.Question;
import com.quizserver.repository.HintRepository;
import com.quizserver.repository.QuestionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class HintService {


    private final HintRepository hintRepository;
    private final QuestionRepository questionRepository;

    public HintService(HintRepository hintRepository, QuestionRepository questionRepository) {
        this.hintRepository = hintRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public Hint addHintToEntity(Long questionId, String content) {

        // Load Question kèm Hint (đảm bảo cập nhật đúng)
        Question question = questionRepository.getQuestionWithHints(questionId);

        Hint hint = new Hint();
        hint.setContent(content);
        hint.setQuestion(question);

        question.getHints().add(hint);

        hintRepository.save(hint);
        questionRepository.save(question);

        return hint;
    }

    @Transactional
    public void deleteHint(Long hintId) {
        hintRepository.deleteById(hintId);
    }

    public List<Hint> getHints(Long questionId) {
        return questionRepository.getQuestionWithHints(questionId).getHints();
    }

    public Question getQuestion(Long questionId) {
        return questionRepository.getQuestionWithHints(questionId);
    }
}
