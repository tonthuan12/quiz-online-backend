package com.quizserver.service.teacherhot;

import com.quizserver.dto.TeacherHotDTO;
import com.quizserver.entities.Lesson;
import com.quizserver.entities.LessonRating;
import com.quizserver.entities.TeacherHot;
import com.quizserver.entities.User;
import com.quizserver.enums.UserRole;
import com.quizserver.repository.TeacherHotRepository;
import com.quizserver.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeacherHotServiceImpl {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherHotRepository teacherHotRepository;

    @Transactional
    public TeacherHot calculateAndSaveHot(User teacher) {
        if (teacher.getRole() != UserRole.TEACHER) return null;

        // 1. Tổng lượt xem
        long totalViews = teacher.getLessons().stream()
                .mapToLong(l -> l.getViewCount() == null ? 0L : l.getViewCount())
                .sum();

        // 2. Trung bình rating
        double avgRating = teacher.getLessons().stream()
                .flatMap(lesson -> lesson.getLessonRatings() != null
                        ? lesson.getLessonRatings().stream()
                        : List.<LessonRating>of().stream())
                .mapToInt(LessonRating::getStars)
                .average()
                .orElse(0);

        // 3. Công thức điểm Hot (đã scale view)
        // View càng nhiều ảnh hưởng càng lớn nhưng không đè rating
        double score = avgRating * 0.7 + (Math.log10(totalViews + 1)) * 0.3;

        // 4. Lấy hoặc tạo mới TeacherHot
        TeacherHot hot = teacherHotRepository.findByTeacherId(teacher.getId());
        if (hot == null) {
            hot = new TeacherHot();
            hot.setTeacher(teacher);
        }

        hot.setTotalViews(totalViews);
        hot.setAvgRating(avgRating);
        hot.setScore(score);

        return teacherHotRepository.save(hot);
    }

    @Transactional
    public List<TeacherHot> updateAllHotTeachers() {
        List<User> teachers = userRepository.findByRole(UserRole.TEACHER);
        return teachers.stream()
                .map(this::calculateAndSaveHot)
                .collect(Collectors.toList());
    }

    public List<TeacherHot> getHotTeachers() {
        return teacherHotRepository.findAll().stream()
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .collect(Collectors.toList());
    }

    public List<TeacherHotDTO> getHotTeachersDto() {
        return teacherHotRepository.findAll().stream()
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .map(h -> {
                    TeacherHotDTO dto = new TeacherHotDTO();
                    dto.setId(h.getId());
                    dto.setTeacherId(h.getTeacher().getId());
                    dto.setName(h.getTeacher().getName());
                    dto.setAvatarUrl(h.getTeacher().getAvatarUrl());
                    dto.setSpecialization(h.getTeacher().getSpecialization());
                    dto.setTotalViews(h.getTotalViews());
                    dto.setAvgRating(h.getAvgRating());
                    dto.setScore(h.getScore());
                    return dto;
                })
                .collect(Collectors.toList());
    }


}
