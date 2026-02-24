package com.openchat.dto;

import java.time.Instant;

public record RoomResponse(Long roomId, String roomName, String createdBy, Instant createdAt) {}
