package com.quizserver.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.quizserver.dto.LessonDTO;
import com.quizserver.enums.LessonStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;          // Tiêu đề bài giảng

    @Lob
    private String description;    // Mô tả ngắn

    private String fileUrl;        // Link slide hoặc video

    private String fileType;       // "slide" hoặc "video"

    @Column(nullable = false)
    private boolean deleted = false;


    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;

    @ManyToOne
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    @OneToOne
    @JoinColumn(name = "test_id")
    @JsonIgnore
    private Test test;


    @ManyToOne
    @JoinColumn(name = "teacher_id")
    @JsonIgnore
    private User teacher;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<LessonRating> lessonRatings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LessonStatus status = LessonStatus.PENDING;

    // ===== LỊCH SỬ YÊU CẦU GỠ BÀI =====

    // Thời điểm giảng viên gửi yêu cầu gỡ
    @Column(name = "delete_requested_at")
    private LocalDateTime deleteRequestedAt;

    // Thời điểm admin xử lý yêu cầu (duyệt / từ chối)
    @Column(name = "delete_decision_at")
    private LocalDateTime deleteDecisionAt;

    // Người xử lý yêu cầu (ADMIN)
    @Column(name = "delete_decision_by")
    private String deleteDecisionBy;

    // Kết quả xử lý yêu cầu gỡ
    @Enumerated(EnumType.STRING)
    @Column(name = "delete_decision_status")
    private LessonStatus deleteDecisionStatus;


    public LessonDTO getDto() {
        LessonDTO dto = new LessonDTO();
        dto.setId(id);
        dto.setTitle(title);
        dto.setDescription(description);
        dto.setFileUrl(fileUrl);
        dto.setFileType(fileType);

        dto.setTeacherId(teacher != null ? teacher.getId() : null);
        dto.setTeacherName(teacher != null ? teacher.getName() : null);

        dto.setChapterId(chapter != null ? chapter.getId() : null);
        dto.setTestId(test != null ? test.getId() : null);
        dto.setViewCount(this.viewCount);

        dto.setStatus(status);


        return dto;
    }
}
