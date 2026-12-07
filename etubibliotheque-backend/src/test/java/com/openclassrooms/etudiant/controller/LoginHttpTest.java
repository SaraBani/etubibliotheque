package com.openclassrooms.etudiant.controller;

import com.openclassrooms.etudiant.configuration.security.CustomUserDetailService;
import com.openclassrooms.etudiant.configuration.security.SpringSecurityConfig;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.mapper.UserDtoMapper;
import com.openclassrooms.etudiant.repository.UserRepository;
import com.openclassrooms.etudiant.service.JwtService;
import com.openclassrooms.etudiant.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class, properties = {
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="})
@Import({SpringSecurityConfig.class, UserService.class, JwtService.class, LoginHttpTest.ProtectedEndpoint.class})
class LoginHttpTest {
    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;
    @Autowired PasswordEncoder encoder;
    @MockitoBean UserRepository repository;
    @MockitoBean UserDtoMapper mapper;
    @MockitoBean CustomUserDetailService userDetailsService;

    @BeforeEach
    void prepareAccount() {
        User user = new User();
        user.setLogin("agent");
        user.setPassword(encoder.encode("password"));
        when(repository.findByLogin("agent")).thenReturn(Optional.of(user));
    }

    @Test
    void loginJsonReturnsUsableBearerToken() throws Exception {
        var result = mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"agent\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn();
        String token = result.getResponse().getContentAsString();
        assertThat(jwtService.validateToken(token).getSubject()).isEqualTo("agent");
        mvc.perform(get("/test/protected").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(content().string("ok"));
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"agent\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownAccountIsUnauthorized() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"unknown\",\"password\":\"password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingFieldsAreBadRequest() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void protectedRouteRequiresValidToken() throws Exception {
        mvc.perform(get("/test/protected")).andExpect(status().isUnauthorized());
        mvc.perform(get("/test/protected").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void angularPreflightIsAllowed() throws Exception {
        mvc.perform(options("/api/login").header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @RestController
    static class ProtectedEndpoint {
        @GetMapping("/test/protected")
        String protectedRoute() { return "ok"; }
    }
}
