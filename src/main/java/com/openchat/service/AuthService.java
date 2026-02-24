package com.openchat.service;

import com.openchat.config.JwtProvider;
import com.openchat.dto.AuthResponse;
import com.openchat.model.RefreshToken;
import com.openchat.model.User;
import com.openchat.repository.jdbc.RefreshTokenRepository;
import com.openchat.repository.jdbc.UserRepository;
import io.hypersistence.tsid.TSID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProvider jwtProvider;
    private final TSID.Factory tsidFactory;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       JwtProvider jwtProvider,
                       TSID.Factory tsidFactory) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProvider = jwtProvider;
        this.tsidFactory = tsidFactory;
    }

    public void signup(String nickname, String password) {
        if (userRepository.findByNickname(nickname).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 닉네임입니다.");
        }
        User user = User.create(tsidFactory.generate().toLong(), nickname, passwordEncoder.encode(password), Instant.now());
        userRepository.save(user);
    }

    public AuthResponse login(String nickname, String password) {
        Optional<User> userOpt = userRepository.findByNickname(nickname);
        if (userOpt.isEmpty() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            throw new IllegalArgumentException("닉네임 또는 비밀번호가 올바르지 않습니다.");
        }
        User user = userOpt.get();
        return issueTokens(user.getId(), user.getNickname());
    }

    public AuthResponse refresh(String refreshTokenStr) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshTokenStr);
        if (tokenOpt.isEmpty()) {
            throw new IllegalArgumentException("유효하지 않은 리프레시 토큰입니다.");
        }

        RefreshToken refreshToken = tokenOpt.get();
        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.deleteByToken(refreshTokenStr);
            throw new IllegalArgumentException("만료된 리프레시 토큰입니다.");
        }

        refreshTokenRepository.deleteByToken(refreshTokenStr);
        User user = userRepository.findById(refreshToken.getUserId()).orElseThrow();
        return issueTokens(user.getId(), user.getNickname());
    }

    private AuthResponse issueTokens(Long userId, String nickname) {
        String accessToken = jwtProvider.generateAccessToken(userId, nickname);
        String refreshTokenStr = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusMillis(jwtProvider.getRefreshExpirationMs());

        RefreshToken refreshToken = RefreshToken.create(tsidFactory.generate().toLong(), refreshTokenStr, userId, expiresAt);
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshTokenStr, userId, nickname);
    }
}
