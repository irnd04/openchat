package com.openchat.dto;

import java.time.Instant;
import java.util.UUID;

public record RoomResponse(UUID roomId, String roomName, String createdBy, Instant createdAt) {}
