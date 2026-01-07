package com.quizserver.entities;

import com.quizserver.dto.TestDTO;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data

public class Test {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String title;

    private String description;

    private long time;

    private boolean isSubmitted;

    private String difficulty;

    @Column(nullable = false)
    private boolean deleted = false;


    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions;

    @OneToOne(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    private Lesson lesson;

    @ManyToOne
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;


    @ManyToMany
    @JoinTable(
            name = "test_prerequisite_chapters",
            joinColumns = @JoinColumn(name = "test_id"),
            inverseJoinColumns = @JoinColumn(name = "chapter_id")
    )
    private List<Chapter> prerequisiteChapters = new ArrayList<>();


    public TestDTO getDto() {
        TestDTO dto = new TestDTO();

        dto.setId(id);
        dto.setTitle(title);
        dto.setDescription(description);
        dto.setTime(time);
        dto.setDifficulty(difficulty);
        //dto.setSubmitted(false);  // default
        TestResult testResult = new TestResult();
        testResult.setSubmitted(true);



        // Gán môn học
        if (subject != null) {
            dto.setSubjectId(subject.getId());
        }

        // Gán chương
        if (chapter != null) {
            dto.setChapterId(chapter.getId());
        }

        // Gán danh sách chương yêu cầu
        if (prerequisiteChapters != null) {
            dto.setPrerequisiteChapterIds(
                    prerequisiteChapters.stream()
                            .map(Chapter::getId)
                            .toList()
            );
        }

        return dto;
    }

}
