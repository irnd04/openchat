package com.openchat.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public record ParticipantResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING) Long userId,
        String nickname,
        Instant joinedAt) {}
