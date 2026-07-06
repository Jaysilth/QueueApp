package com.queueapp.backend.service;

import com.queueapp.backend.dto.auth.AuthenticationRequest;
import com.queueapp.backend.dto.auth.AuthenticationResponse;
import com.queueapp.backend.dto.auth.RefreshTokenRequest;
import com.queueapp.backend.entity.User;
import com.queueapp.backend.errorhandling.UnauthorizedException;
import com.queueapp.backend.repository.UserRepository;
import com.queueapp.backend.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final long accessExpiration;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       @Value("${jwt.access-expiration}") long accessExpiration) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.accessExpiration = accessExpiration;
    }

    public AuthenticationResponse login(AuthenticationRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                user.getId(), user.getUsername());

        return new AuthenticationResponse(accessToken, refreshToken, "Bearer",
                accessExpiration, user.getUsername(), user.getRole());
    }

    public AuthenticationResponse refresh(RefreshTokenRequest request) {
        if (!jwtTokenProvider.validateRefreshToken(request.getRefreshToken())) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        String username = jwtTokenProvider.getUsernameFromToken(request.getRefreshToken());
        Long userId = jwtTokenProvider.getUserIdFromToken(request.getRefreshToken());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                userId, username, user.getRole());
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userId, username);

        return new AuthenticationResponse(newAccessToken, newRefreshToken, "Bearer",
                accessExpiration, username, user.getRole());
    }
}
