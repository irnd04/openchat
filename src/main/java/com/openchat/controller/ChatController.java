package com.openchat.controller;

import com.openchat.dto.MessageResponse;
import com.openchat.dto.SendMessageRequest;
import com.openchat.service.MessageService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class ChatController {

    private final MessageService messageService;

    public ChatController(MessageService messageService) {
        this.messageService = messageService;
    }

    private String getNickname(SimpMessageHeaderAccessor accessor) {
        Map<String, Object> attrs = accessor.getSessionAttributes();
        return attrs != null ? (String) attrs.get("nickname") : null;
    }

    private Long getUserId(SimpMessageHeaderAccessor accessor) {
        Map<String, Object> attrs = accessor.getSessionAttributes();
        return attrs != null ? (Long) attrs.get("userId") : null;
    }

    @MessageMapping("/chat.sendMessage/{roomId}")
    @SendTo("/topic/room.{roomId}")
    public MessageResponse sendMessage(@DestinationVariable String roomId,
                                       SendMessageRequest request,
                                       SimpMessageHeaderAccessor accessor) {
        long id = Long.parseLong(roomId);
        String nickname = getNickname(accessor);
        return messageService.saveMessage(id, new SendMessageRequest(nickname, request.content()));
    }
}
