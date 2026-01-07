package com.quizserver.service.teacher;

import com.quizserver.entities.Subject;
import com.quizserver.entities.User;
import com.quizserver.enums.UserRole;
import com.quizserver.repository.SubjectRepository;
import com.quizserver.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TeacherServiceImpl {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;


    public String assignSubjectToTeacher(Long teacherId, Long subjectId) {

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));

        if (teacher.getRole() != UserRole.TEACHER) {
            throw new RuntimeException("Người dùng này không phải giáo viên!");
        }

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy môn học"));

        // Kiểm tra trùng
        boolean exists = teacher.getSubjects().stream()
                .anyMatch(s -> s.getId().equals(subjectId));

        if (exists) {
            return "Giáo viên đã dạy môn này rồi!";
        }

        // Gán môn
        teacher.getSubjects().add(subject);
        userRepository.save(teacher);

        return "Gán môn học cho giáo viên thành công!";
    }
}
