package com.quizserver.controller;

import com.quizserver.dto.UserDTO;
import com.quizserver.entities.User;
import com.quizserver.enums.UserRole;
import com.quizserver.repository.TestResultRepository;
import com.quizserver.repository.UserRepository;
import com.quizserver.service.mail.EmailService;
import com.quizserver.service.user.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/auth")
@CrossOrigin("*")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private EmailService emailService;






    @PostMapping("/sign-up")
    public ResponseEntity<?> signupUser(@RequestBody User user) {
        if(userService.hasUserWithEmail(user.getEmail())) {
            return new ResponseEntity<>("User already exists", HttpStatus.NOT_ACCEPTABLE);
        }

        User createdUser = userService.createUser(user);
        if(createdUser == null) {
            return new ResponseEntity<>("User not created, come again later", HttpStatus.NOT_ACCEPTABLE);
        }

        return new ResponseEntity<>(createdUser, HttpStatus.OK);
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            User loggedInUser = userService.login(user);
            if (loggedInUser == null) {
                return new ResponseEntity<>("Sai email hoặc mật khẩu", HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(loggedInUser);
        } catch (IllegalStateException e) {
            // 👇 Trả về thông báo cho frontend
            return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("/info-by-id")
    public ResponseEntity<UserDTO> getUserInfoById(@RequestParam Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));
        return ResponseEntity.ok(user.getDto());
    }



    @GetMapping("/all")
    public ResponseEntity<?> getAllTests(){
        try{
            return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping(value = "/users/{id}", consumes = "multipart/form-data")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @RequestPart("name") String name,
            @RequestPart(value = "phone", required = false) String phone,
            @RequestPart(value = "address", required = false) String address,
            @RequestPart("role") String role,
            @RequestPart(value = "bio", required = false) String bio,
            @RequestPart(value = "specialization", required = false) String specialization,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));

        user.setName(name);
        user.setPhone(phone);
        user.setAddress(address);
        user.setRole(UserRole.valueOf(role));
        user.setBio(bio);
        user.setSpecialization(specialization);

        // Xử lý lưu ảnh nếu có
        if (image != null && !image.isEmpty()) {
            String imageUrl = userService.saveUserImage(image);
            user.setAvatarUrl(imageUrl);
        }


        userRepository.save(user);

        return ResponseEntity.ok(user.getDto());
    }



    @GetMapping("/stats/{userId}")
    public ResponseEntity<?> getUserStats(@PathVariable Long userId) {
        long totalCompletedTests = testResultRepository.countByUser_IdAndIsSubmittedTrue(userId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCompletedTests", totalCompletedTests);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/info")
    public ResponseEntity<UserDTO> getUserInfo(@RequestParam String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user.getDto());
    }
    // ===================== Sign up teacher =====================

    @PostMapping("/sign-up-teacher")
    public ResponseEntity<?> signupTeacher(@RequestBody User user) {
        // ✅ Kiểm tra dữ liệu trống
        if (user.getName() == null || user.getName().trim().isEmpty() ||
                user.getEmail() == null || user.getEmail().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return new ResponseEntity<>("Vui lòng nhập đầy đủ thông tin bắt buộc (Tên, Email, Mật khẩu).", HttpStatus.BAD_REQUEST);
        }

        // ✅ Kiểm tra email có hợp lệ không (regex đơn giản)
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return new ResponseEntity<>("Email không hợp lệ!", HttpStatus.BAD_REQUEST);
        }

        Optional<User> existingUserOpt = userRepository.findByEmail(user.getEmail());

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            if (existingUser.getRole() == UserRole.TEACHER || existingUser.getRole() == UserRole.USER) {
                return new ResponseEntity<>("Email đã tồn tại", HttpStatus.NOT_ACCEPTABLE);
            }
            if (existingUser.getRole() == UserRole.PENDING_TEACHER) {
                return new ResponseEntity<>("Tài khoản của bạn đang chờ admin duyệt.", HttpStatus.OK);
            }
        }

        user.setRole(UserRole.PENDING_TEACHER);
        User createdUser = userService.createUser(user);

        if (createdUser == null) {
            return new ResponseEntity<>("Không thể tạo tài khoản, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>("Đăng ký giảng viên thành công, vui lòng chờ admin duyệt.", HttpStatus.OK);
    }





    // ===================== Approve teacher (admin) =====================
    @PutMapping("/approve-teacher/{id}")
    public ResponseEntity<Map<String, String>> approveTeacher(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));

        if (user.getRole() != UserRole.PENDING_TEACHER) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Người dùng này không phải đang chờ duyệt giảng viên"));
        }

        user.setRole(UserRole.TEACHER);
        userRepository.save(user);

        // ✅ Gửi mail thông báo
        emailService.sendEmail(
                user.getEmail(),
                "Tài khoản giảng viên được phê duyệt",
                "Xin chào " + user.getName() + ",\n\n"
                        + "Tài khoản giảng viên của bạn đã được admin phê duyệt.\n"
                        + "Bạn có thể đăng nhập và bắt đầu đăng bài giảng tại hệ thống.\n\n"
                        + "Trân trọng,\nĐội ngũ QuizSystem"
        );

        return ResponseEntity.ok(Map.of("message", "✅ Giảng viên đã được phê duyệt và email thông báo đã gửi."));
    }

    @DeleteMapping("/reject-teacher/{id}")
    public ResponseEntity<Map<String, String>> rejectTeacher(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));

        // ✅ Gửi mail trước khi xóa
        emailService.sendEmail(
                user.getEmail(),
                "Tài khoản giảng viên bị từ chối",
                "Xin chào " + user.getName() + ",\n\n"
                        + "Rất tiếc, tài khoản giảng viên của bạn đã bị từ chối bởi quản trị viên.\n"
                        + "Nếu bạn muốn biết lý do hoặc đăng ký lại, vui lòng liên hệ với admin.\n\n"
                        + "Trân trọng,\nĐội ngũ QuizSystem"
        );

        userRepository.delete(user);
        return ResponseEntity.ok(Map.of("message", "❌ Đã từ chối và xoá tài khoản giảng viên, email thông báo đã gửi."));
    }


    @GetMapping("/teachers")
    public ResponseEntity<?> getAllTeachers() {
        try {
            List<User> teachers = userService.getAllTeachers();
            // map sang DTO (nếu User.getDto() đã map avatar/bio/specialization)
            List<UserDTO> teacherDtos = teachers.stream()
                    .map(User::getDto)
                    .collect(Collectors.toList());
            return new ResponseEntity<>(teacherDtos, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
