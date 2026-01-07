package com.quizserver.service.lesson;

import com.quizserver.entities.Chapter;
import com.quizserver.entities.Lesson;
import com.quizserver.entities.LessonCompletion;
import com.quizserver.entities.User;
import com.quizserver.repository.LessonCompletionRepository;
import com.quizserver.repository.LessonRepository;
import com.quizserver.repository.UserRepository;
import com.quizserver.service.chapter.ChapterService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonCompletionService {
    private final LessonCompletionRepository repo;
    private final LessonRepository lessonRepo;
    private final UserRepository userRepo;
    private final ChapterService chapterService;

    @Transactional
    public void completeLesson(Long lessonId, Long userId) {

        if (repo.existsByUser_IdAndLesson_Id(userId, lessonId)) return;

        Lesson lesson = lessonRepo.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ 1. Lưu lesson_completion
        LessonCompletion lc = new LessonCompletion();
        lc.setLesson(lesson);
        lc.setUser(user);
        repo.save(lc);

        // ✅ 2. Kiểm tra CHAPTER
        Chapter chapter = lesson.getChapter();

        // lấy tất cả lesson của chapter
        List<Lesson> allLessons =
                lessonRepo.findByChapter_Id(chapter.getId());

        // lấy lesson user đã hoàn thành trong chapter
        List<Long> completedLessonIds =
                repo.findCompletedLessonIdsInChapter(userId, chapter.getId());

        // ✅ 3. Nếu học hết lesson → COMPLETE CHAPTER
        boolean chapterCompleted = allLessons.stream()
                .allMatch(l -> completedLessonIds.contains(l.getId()));

        if (chapterCompleted) {
            chapterService.completeChapter(userId, chapter.getId());
        }
    }

}
