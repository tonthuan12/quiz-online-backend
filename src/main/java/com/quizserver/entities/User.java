package com.quizserver.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.quizserver.dto.UserDTO;
import com.quizserver.enums.UserRole;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private String email;

    private String password;

    private String name;

    @Enumerated(EnumType.STRING)
    private UserRole role;


    private String phone;

    private String address;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private String specialization;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<TestResult> testResults;

    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Lesson> lessons;

    @ManyToMany
    @JoinTable(
            name = "teacher_subject",
            joinColumns = @JoinColumn(name = "teacher_id"),
            inverseJoinColumns = @JoinColumn(name = "subject_id")
    )
    @JsonIgnore
    private List<Subject> subjects = new ArrayList<>();



    public UserDTO getDto() {
        UserDTO dto = new UserDTO();
        dto.setId(id);
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setName(name);
        dto.setRole(role);
        dto.setPhone(phone);
        dto.setAddress(address);

        dto.setAvatarUrl(avatarUrl);
        dto.setBio(bio);
        dto.setSpecialization(specialization);

        if (this.testResults != null) {
            dto.setTestResults(
                    this.testResults.stream()
                            .map(TestResult::getDto)
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }


}
