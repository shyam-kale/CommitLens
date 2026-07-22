package com.commitlens.core.user;

import com.commitlens.core.common.exception.ConflictException;
import com.commitlens.core.common.exception.InvalidCredentialsException;
import com.commitlens.core.security.JwtTokenProvider;
import com.commitlens.core.user.dto.AuthResponse;
import com.commitlens.core.user.dto.LoginRequest;
import com.commitlens.core.user.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username '" + request.username() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();

        User saved = userRepository.save(user);
        String token = tokenProvider.generateToken(saved.getId(), saved.getUsername());

        return AuthResponse.bearer(token, userMapper.toSummary(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        String token = tokenProvider.generateToken(user.getId(), user.getUsername());
        return AuthResponse.bearer(token, userMapper.toSummary(user));
    }
}
