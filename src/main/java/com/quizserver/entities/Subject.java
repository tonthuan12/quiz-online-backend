package com.quizserver.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.quizserver.dto.SubjectDTO;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Entity
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Chapter> chapters = new ArrayList<>();

//    @ManyToMany(mappedBy = "subjects")
//    @JsonIgnore
//    private List<User> teachers = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;


    public SubjectDTO getDto() {
        SubjectDTO dto = new SubjectDTO();
        dto.setId(this.id);
        dto.setName(this.name);
        dto.setCreatedAt(this.createdAt);
        dto.setChapters(
                this.chapters.stream()
                        .map(Chapter::getDto) // cần có getDto ở Chapter
                        .collect(Collectors.toList())
        );

        return dto;
    }


}
