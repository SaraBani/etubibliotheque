package com.openclassrooms.etudiant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.repository.StudentRepository;
import com.openclassrooms.etudiant.repository.UserRepository;
import com.openclassrooms.etudiant.service.JwtService;
import com.openclassrooms.etudiant.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.docker.compose.enabled=false",
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="})
@AutoConfigureMockMvc
@Testcontainers
class StudentControllerTest {
    private static final String URL = "/api/students";

    @Container
    static MySQLContainer mySQLContainer = new MySQLContainer("mysql:8.4");

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;
    @Autowired private JwtService jwtService;

    private String token;

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> mySQLContainer.getJdbcUrl());
        registry.add("spring.datasource.username", () -> mySQLContainer.getUsername());
        registry.add("spring.datasource.password", () -> mySQLContainer.getPassword());
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
    }

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setFirstName("Agent");
        user.setLastName("Library");
        user.setLogin("student-test-agent");
        user.setPassword("password");
        userService.register(user);
        token = jwtService.generateToken(userRepository.findByLogin("student-test-agent").orElseThrow());
    }

    @AfterEach
    void cleanUp() {
        studentRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createStudentReturnsCreatedStudent() throws Exception {
        // GIVEN : une requete de creation valide.
        StudentRequestDTO request = request("Jane", "Doe", "jane@example.com");

        // WHEN / THEN : l'API cree l'etudiant et retourne HTTP 201 avec ses donnees.
        mockMvc.perform(MockMvcRequestBuilders.post(URL)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").isNumber())
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName").value("Jane"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.lastName").value("Doe"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email").value("jane@example.com"));
    }

    @Test
    void listStudentsReturnsStudents() throws Exception {
        // GIVEN : un etudiant est present dans la base MySQL de test.
        studentRepository.save(student("Jane", "Doe", "jane@example.com"));

        // WHEN / THEN : GET retourne HTTP 200 et la liste des etudiants.
        mockMvc.perform(MockMvcRequestBuilders.get(URL)
                        .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].firstName").value("Jane"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].email").value("jane@example.com"));
    }

    @Test
    void getStudentByIdReturnsStudent() throws Exception {
        // GIVEN : un etudiant existe et son identifiant est connu.
        Student saved = studentRepository.save(student("Jane", "Doe", "jane@example.com"));

        // WHEN / THEN : GET /{id} retourne HTTP 200 et le bon etudiant.
        mockMvc.perform(MockMvcRequestBuilders.get(URL + "/" + saved.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(saved.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName").value("Jane"));
    }

    @Test
    void updateStudentReturnsUpdatedStudent() throws Exception {
        // GIVEN : un etudiant existe et de nouvelles donnees sont preparees.
        Student saved = studentRepository.save(student("Jane", "Doe", "jane@example.com"));
        StudentRequestDTO update = request("Janet", "Doe", "janet@example.com");

        // WHEN / THEN : PUT /{id} retourne HTTP 200 avec les nouvelles donnees.
        mockMvc.perform(MockMvcRequestBuilders.put(URL + "/" + saved.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(saved.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName").value("Janet"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email").value("janet@example.com"));
    }

    @Test
    void deleteStudentReturnsNoContent() throws Exception {
        // GIVEN : un etudiant existe.
        Student saved = studentRepository.save(student("Jane", "Doe", "jane@example.com"));

        // WHEN / THEN : DELETE /{id} retourne HTTP 204.
        mockMvc.perform(MockMvcRequestBuilders.delete(URL + "/" + saved.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    private StudentRequestDTO request(String firstName, String lastName, String email) {
        return new StudentRequestDTO(firstName, lastName, email);
    }

    private Student student(String firstName, String lastName, String email) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        return student;
    }
}
