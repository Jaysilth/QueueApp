package com.queueapp.backend.service;

import com.queueapp.backend.dto.auth.AuthenticationRequest;
import com.queueapp.backend.dto.auth.AuthenticationResponse;
import com.queueapp.backend.entity.User;
import com.queueapp.backend.repository.UserRepository;
import com.queueapp.backend.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtTokenProvider, 3600000L);
    }

    @Test
    void login_WithValidCredentials_ReturnsAuthResponse() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setRole("ROLE_STAFF");
        user.setActive(true);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(1L, "testuser", "ROLE_STAFF"))
                .thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(1L, "testuser"))
                .thenReturn("refresh-token");
        when(userRepository.save(any(User.class))).thenReturn(user);

        AuthenticationRequest request = new AuthenticationRequest("testuser", "password");
        AuthenticationResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("ROLE_STAFF", response.getRole());
        assertEquals("testuser", response.getUsername());
    }

    @Test
    void login_WithInvalidPassword_ThrowsException() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("encodedPassword");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

        AuthenticationRequest request = new AuthenticationRequest("testuser", "wrongpassword");
        assertThrows(com.queueapp.backend.errorhandling.UnauthorizedException.class,
                () -> authService.login(request));
    }
}
