package com.openchat.dto;

public record AuthResponse(String token, String refreshToken, String nickname) {}
