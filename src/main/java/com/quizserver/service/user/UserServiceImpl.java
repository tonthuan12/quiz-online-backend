package com.quizserver.service.user;

import com.quizserver.entities.Question;
import com.quizserver.entities.User;
import com.quizserver.enums.UserRole;
import com.quizserver.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    private final String uploadDir = System.getProperty("user.dir") + "/uploads";


    @PostConstruct
    private void createAdminUser(){
        Optional<User> optionalUser = userRepository.findFirstByRole(UserRole.ADMIN);
        if (optionalUser.isEmpty()){
            User user = new User();
            user.setName("Admin");
            user.setEmail("admin@gmail.com");
            user.setPassword("admin");
            user.setRole(UserRole.ADMIN);
            user.setPhone("0902827377");
            user.setAddress("CaoLo");

            userRepository.save(user);
        }
    }

    public Boolean hasUserWithEmail(String email){
        return userRepository.findFirstByEmail(email) != null;
    }

    public User createUser(User user) {
        if (user.getRole() == null) {
            user.setRole(UserRole.USER); // Chỉ set mặc định nếu chưa có role
        }
        return userRepository.save(user);
    }

    public User login(User user){
        Optional<User> optionalUser = userRepository.findByEmail(user.getEmail());
        if (optionalUser.isPresent() && user.getPassword().equals(optionalUser.get().getPassword())) {
            User foundUser = optionalUser.get();

            // ✅ Kiểm tra nếu là giảng viên chờ duyệt thì không cho login
            if (foundUser.getRole() == UserRole.PENDING_TEACHER) {
                throw new IllegalStateException("Tài khoản giảng viên của bạn đang chờ Admin duyệt.");
            }

            return foundUser;
        }
        return null;
    }

    public User getUserByEmail(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        return optionalUser.orElse(null);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User updateUser(Long userId, User dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));

        user.setId(dto.getId());
        user.setName(dto.getName());
        user.setPassword(dto.getPassword());
        user.setEmail(dto.getEmail());
        user.setAddress(dto.getAddress());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());

        return userRepository.save(user);
    }

    @Override
    public List<User> getAllTeachers() {
        return userRepository.findByRole(UserRole.TEACHER);
    }

    @Override
    public String saveUserImage(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;

        try {
            // Tạo folder uploads nếu chưa có
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Lấy tên file gốc và chuẩn hóa
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
            String fileName = System.currentTimeMillis() + "_" + originalFileName;

            Path filePath = uploadPath.resolve(fileName);

            // Lưu file vào folder
            file.transferTo(filePath.toFile());

            // Trả về URL full path để frontend gọi
            return "/uploads/" + fileName;

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu file: " + e.getMessage());
        }
    }



}
