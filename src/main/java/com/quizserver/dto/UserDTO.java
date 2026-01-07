package com.quizserver.dto;

import com.quizserver.enums.UserRole;
import lombok.Data;

import java.util.List;

@Data
public class UserDTO {
    private Long id;

    private String email;

    private String password;

    private String name;

    private UserRole role;

    private String phone;

    private String address;

    private String avatarUrl;
    private String bio;
    private String specialization;

    private List<TestResultDTO> testResults;
}
