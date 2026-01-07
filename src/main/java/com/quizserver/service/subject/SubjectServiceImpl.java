package com.quizserver.service.subject;

import com.quizserver.dto.SubjectDTO;
import com.quizserver.entities.Subject;
import com.quizserver.repository.ChapterRepository;
import com.quizserver.repository.SubjectRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubjectServiceImpl implements SubjectService {
    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private ChapterRepository chapterRepository;


//    @Autowired
//    private UserRepository userRepository;

    @Override
    public SubjectDTO createSubject(SubjectDTO dto) {
        if (subjectRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Môn học đã tồn tại");
        }
        Subject subject = new Subject();
        subject.setName(dto.getName());
        return subjectRepository.save(subject).getDto();
    }

    @Override
    public List<SubjectDTO> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(Subject::getDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteSubject(Long id) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy môn học"));

        long chapterCount = chapterRepository.countBySubjectId(id);

        if (chapterCount > 0) {
            throw new IllegalStateException(
                    "Không thể xoá môn học vì đang có "
                            + chapterCount
                            + " chương học. Vui lòng xoá chương trước."
            );
        }

        subjectRepository.delete(subject);
    }


    @Override
    public boolean checkSubjectExist(String name) {
        return subjectRepository.existsByName(name);
    }

    @Override
    public SubjectDTO updateSubject(Long id, SubjectDTO dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy môn học với ID: " + id));

        subject.setName(dto.getName());
        return subjectRepository.save(subject).getDto();
    }

//    public void assignSubjectToTeacher(Long teacherId, Long subjectId) {
//        User teacher = userRepository.findById(teacherId)
//                .orElseThrow(() -> new RuntimeException("Teacher not found"));
//
//        Subject subject = subjectRepository.findById(subjectId)
//                .orElseThrow(() -> new RuntimeException("Subject not found"));
//
//        teacher.getSubjects().add(subject);
//        userRepository.save(teacher);
//    }

    @Override
    public List<SubjectDTO> getSubjectsByTeacher(Long teacherId) {

        return subjectRepository.findByTeacherId(teacherId)
                .stream()
                .map(Subject::getDto)
                .collect(Collectors.toList());
    }



}
