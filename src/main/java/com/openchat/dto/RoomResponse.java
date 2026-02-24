package com.openchat.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record RoomResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING) Long roomId,
        String roomName,
        String createdBy,
        Instant createdAt) {}
