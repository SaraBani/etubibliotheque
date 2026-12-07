package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.exception.StudentNotFoundException;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;
    private final StudentDtoMapper studentDtoMapper;

    public StudentResponseDTO create(StudentRequestDTO requestDTO) {
        Student student = studentDtoMapper.toEntity(requestDTO);
        return studentDtoMapper.toResponseDTO(studentRepository.save(student));
    }

    public List<StudentResponseDTO> findAll() {
        return studentRepository.findAll().stream()
                .map(studentDtoMapper::toResponseDTO)
                .toList();
    }

    public StudentResponseDTO findById(Long id) {
        return studentDtoMapper.toResponseDTO(getStudent(id));
    }

    public StudentResponseDTO update(Long id, StudentRequestDTO requestDTO) {
        Student student = getStudent(id);
        studentDtoMapper.updateEntity(requestDTO, student);
        return studentDtoMapper.toResponseDTO(studentRepository.save(student));
    }

    public void delete(Long id) {
        Student student = getStudent(id);
        studentRepository.delete(student);
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }
}
