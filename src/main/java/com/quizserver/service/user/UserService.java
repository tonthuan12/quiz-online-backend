package com.quizserver.service.user;

import com.quizserver.dto.QuestionDTO;
import com.quizserver.entities.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {
    Boolean hasUserWithEmail(String email);

    User createUser(User user);

    User login(User user);

    User getUserByEmail(String email);

    List<User> getAllUsers();

    void deleteUser(Long id);

    User updateUser(Long userId, User dto);

    public User getUserById(Long id);

    List<User> getAllTeachers();

    String saveUserImage(MultipartFile file);

}
