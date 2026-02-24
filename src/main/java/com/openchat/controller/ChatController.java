package com.openchat.controller;

import com.openchat.dto.MessageResponse;
import com.openchat.dto.SendMessageRequest;
import com.openchat.service.MessageService;
import com.openchat.service.ParticipantService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class ChatController {

    private final MessageService messageService;
    private final ParticipantService participantService;

    public ChatController(MessageService messageService, ParticipantService participantService) {
        this.messageService = messageService;
        this.participantService = participantService;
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
        MessageResponse saved = messageService.saveMessage(id, new SendMessageRequest(nickname, request.content()));

        // 새 메시지의 unreadCount = 참여자수 - 1 (본인 제외)
        int participantCount = participantService.getParticipants(id).size();
        int unreadCount = Math.max(0, participantCount - 1);

        return new MessageResponse(saved.messageId(), saved.sender(), saved.content(),
                saved.createdAt(), saved.seq(), unreadCount);
    }
}
