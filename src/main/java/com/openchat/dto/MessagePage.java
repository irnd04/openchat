package com.openchat.dto;

import java.util.List;

public record MessagePage(List<MessageResponse> messages, String nextCursor) {}
