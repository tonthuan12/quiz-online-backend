package com.quizserver.service.chapter;
import com.quizserver.dto.ChapterDTO;
import com.quizserver.entities.Chapter;
import com.quizserver.entities.ChapterCompletion;
import com.quizserver.entities.Subject;
import com.quizserver.entities.User;
import com.quizserver.repository.ChapterCompletionRepository;
import com.quizserver.repository.ChapterRepository;
import com.quizserver.repository.SubjectRepository;
import com.quizserver.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ChapterServiceImpl implements ChapterService{
    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private ChapterCompletionRepository chapterCompletionRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ChapterDTO createChapter(ChapterDTO dto) {
        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        Chapter chapter = new Chapter();
        chapter.setTitle(dto.getTitle());
        chapter.setDescription(dto.getDescription());
        chapter.setOrderIndex(dto.getOrderIndex());
        chapter.setSubject(subject);

        chapter = chapterRepository.save(chapter);

        return chapter.getDto();
    }

    @Override
    public ChapterDTO updateChapter(Long id, ChapterDTO dto) {
        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapter not found"));

        chapter.setTitle(dto.getTitle());
        chapter.setDescription(dto.getDescription());
        chapter.setOrderIndex(dto.getOrderIndex());

        if (dto.getSubjectId() != null) {
            Subject subject = subjectRepository.findById(dto.getSubjectId())
                    .orElseThrow(() -> new EntityNotFoundException("Subject not found"));
            chapter.setSubject(subject);
        }

        chapter = chapterRepository.save(chapter);
        return chapter.getDto();
    }

    @Override
    @Transactional
    public void deleteChapter(Long id) {

        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapter not found"));

        long completionCount = chapterCompletionRepository.countByChapterId(id);

        if (completionCount > 0) {
            throw new IllegalStateException(
                    "Không thể xoá chương vì đã có "
                            + completionCount
                            + " dữ liệu tiến độ học. Vui lòng xoá dữ liệu liên quan trước."
            );
        }

        chapterRepository.delete(chapter);
    }


    @Override
    public ChapterDTO getChapterById(Long id) {
        return chapterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapter not found"))
                .getDto();
    }

    @Override
    public List<ChapterDTO> getChaptersBySubject(Long subjectId) {
        return chapterRepository.findBySubjectId(subjectId)
                .stream()
                .map(Chapter::getDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChapterDTO> getAllChapters() {
        return chapterRepository.findAll()
                .stream()
                .map(Chapter::getDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void completeChapter(Long userId, Long chapterId) {
        if (chapterCompletionRepository.existsByUserIdAndChapterId(userId, chapterId)) {
            return;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        ChapterCompletion cc = new ChapterCompletion();
        cc.setUser(user);
        cc.setChapter(chapter);

        chapterCompletionRepository.save(cc);
    }

}
