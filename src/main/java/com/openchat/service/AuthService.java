package com.openchat.service;

import com.openchat.config.JwtProvider;
import com.openchat.model.User;
import com.openchat.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtProvider jwtProvider) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    public void signup(String nickname, String password) {
        if (userRepository.findById(nickname).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 닉네임입니다.");
        }
        User user = new User(nickname, passwordEncoder.encode(password), Instant.now());
        userRepository.save(user);
    }

    public String login(String nickname, String password) {
        Optional<User> userOpt = userRepository.findById(nickname);
        if (userOpt.isEmpty() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            throw new IllegalArgumentException("닉네임 또는 비밀번호가 올바르지 않습니다.");
        }
        return jwtProvider.generateToken(nickname);
    }
}
