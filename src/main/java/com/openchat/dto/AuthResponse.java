package com.openchat.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

public record AuthResponse(
        String token,
        String refreshToken,
        @JsonFormat(shape = JsonFormat.Shape.STRING) Long userId,
        String nickname) {}
