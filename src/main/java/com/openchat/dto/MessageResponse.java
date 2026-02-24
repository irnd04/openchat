package com.openchat.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(UUID messageId, String sender, String content, Instant createdAt, Long seq, int unreadCount) {}
