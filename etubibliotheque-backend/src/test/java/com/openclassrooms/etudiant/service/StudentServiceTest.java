package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private StudentDtoMapper studentDtoMapper;
    @InjectMocks
    private StudentService studentService;

    @Test
    void createStudentReturnsCreatedStudent() {
        // GIVEN : un DTO valide et les conversions attendues.
        StudentRequestDTO request = request();
        Student student = student(1L);
        StudentResponseDTO response = response(1L);
        when(studentDtoMapper.toEntity(request)).thenReturn(student);
        when(studentRepository.save(student)).thenReturn(student);
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        // WHEN : le service cree l'etudiant.
        StudentResponseDTO result = studentService.create(request);

        // THEN : le DTO de l'etudiant cree est retourne.
        assertThat(result).isEqualTo(response);
    }

    @Test
    void findAllStudentsReturnsStudentList() {
        // GIVEN : un etudiant existe en base.
        Student student = student(1L);
        StudentResponseDTO response = response(1L);
        when(studentRepository.findAll()).thenReturn(List.of(student));
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        // WHEN : la liste est demandee.
        List<StudentResponseDTO> result = studentService.findAll();

        // THEN : le service retourne la liste convertie en DTO.
        assertThat(result).containsExactly(response);
    }

    @Test
    void findStudentByIdReturnsStudent() {
        // GIVEN : l'etudiant recherche existe.
        Student student = student(1L);
        StudentResponseDTO response = response(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        // WHEN : l'etudiant est recherche par son identifiant.
        StudentResponseDTO result = studentService.findById(1L);

        // THEN : le bon DTO est retourne.
        assertThat(result).isEqualTo(response);
    }

    @Test
    void updateStudentReturnsUpdatedStudent() {
        // GIVEN : un etudiant existant et de nouvelles donnees valides.
        StudentRequestDTO request = request();
        Student student = student(1L);
        StudentResponseDTO response = response(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(student)).thenReturn(student);
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        // WHEN : l'etudiant est modifie.
        StudentResponseDTO result = studentService.update(1L, request);

        // THEN : le service retourne l'etudiant mis a jour.
        assertThat(result).isEqualTo(response);
        verify(studentDtoMapper).updateEntity(request, student);
    }

    @Test
    void deleteStudentDeletesExistingStudent() {
        // GIVEN : l'etudiant a supprimer existe.
        Student student = student(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        // WHEN : la suppression est demandee.
        studentService.delete(1L);

        // THEN : le repository recoit l'etudiant a supprimer.
        verify(studentRepository).delete(student);
    }

    private StudentRequestDTO request() {
        return new StudentRequestDTO("Jane", "Doe", "jane.doe@example.com");
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setId(id);
        student.setFirstName("Jane");
        student.setLastName("Doe");
        student.setEmail("jane.doe@example.com");
        return student;
    }

    private StudentResponseDTO response(Long id) {
        return new StudentResponseDTO(id, "Jane", "Doe", "jane.doe@example.com");
    }
}
