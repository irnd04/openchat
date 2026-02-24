package com.openchat.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public record RoomResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING) Long roomId,
        String roomName,
        @JsonFormat(shape = JsonFormat.Shape.STRING) Long createdById,
        String createdBy,
        Instant createdAt,
        long unreadCount) {}
