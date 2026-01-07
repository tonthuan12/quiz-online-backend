package com.quizserver.service.chapter;

import com.quizserver.dto.ChapterDTO;

import java.util.List;

public interface ChapterService {
    ChapterDTO createChapter(ChapterDTO dto);
    ChapterDTO updateChapter(Long id, ChapterDTO dto);
    void deleteChapter(Long id);
    ChapterDTO getChapterById(Long id);
    List<ChapterDTO> getChaptersBySubject(Long subjectId);
    List<ChapterDTO> getAllChapters();
    public void completeChapter(Long userId, Long chapterId);
}
