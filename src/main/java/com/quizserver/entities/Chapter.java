package com.quizserver.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.quizserver.dto.ChapterDTO;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Chapter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private Integer orderIndex;

    @Column(nullable = false)
    private boolean deleted = false;


    @ManyToOne
    @JoinColumn(name = "subject_id")
    @JsonIgnore
    private Subject subject;

    public ChapterDTO getDto() {
        ChapterDTO dto = new ChapterDTO();
        dto.setId(this.id);
        dto.setTitle(this.title);
        dto.setDescription(this.description);
        dto.setOrderIndex(this.orderIndex);
        if (this.subject != null) {
            dto.setSubjectId(this.subject.getId());
        }
        return dto;
    }
}
