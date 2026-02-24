package com.openchat.dto;

import java.time.Instant;

public record ParticipantResponse(String nickname, Instant joinedAt) {}
