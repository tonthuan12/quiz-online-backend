package com.quizserver.service.subject;

import com.quizserver.dto.SubjectDTO;

import java.util.List;

public interface SubjectService {
    SubjectDTO createSubject(SubjectDTO dto);
    List<SubjectDTO> getAllSubjects();
    void deleteSubject(Long id);
    boolean checkSubjectExist(String name);
    SubjectDTO updateSubject(Long id, SubjectDTO dto);
    List<SubjectDTO> getSubjectsByTeacher(Long teacherId);


}
