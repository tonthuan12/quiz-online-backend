package com.quizserver.repository;

import com.quizserver.entities.User;
import com.quizserver.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByRole(UserRole role);
    User findFirstByEmail(String email);
    Optional<User> findByEmail(String email);

    Optional<User> findFirstByRole(UserRole role);

}
