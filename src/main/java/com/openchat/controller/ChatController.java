package com.openchat.controller;

import com.openchat.config.WebSocketEventListener;
import com.openchat.dto.MessageResponse;
import com.openchat.dto.ParticipantResponse;
import com.openchat.dto.SendMessageRequest;
import com.openchat.service.MessageService;
import com.openchat.service.ParticipantService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class ChatController {

    private final MessageService messageService;
    private final ParticipantService participantService;
    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketEventListener eventListener;

    public ChatController(MessageService messageService,
                          ParticipantService participantService,
                          SimpMessagingTemplate messagingTemplate,
                          WebSocketEventListener eventListener) {
        this.messageService = messageService;
        this.participantService = participantService;
        this.messagingTemplate = messagingTemplate;
        this.eventListener = eventListener;
    }

    private String getNickname(SimpMessageHeaderAccessor accessor) {
        Map<String, Object> attrs = accessor.getSessionAttributes();
        return attrs != null ? (String) attrs.get("nickname") : null;
    }

    @MessageMapping("/chat.sendMessage/{roomId}")
    @SendTo("/topic/room.{roomId}")
    public MessageResponse sendMessage(@DestinationVariable String roomId,
                                       SendMessageRequest request,
                                       SimpMessageHeaderAccessor accessor) {
        UUID id = UUID.fromString(roomId);
        String nickname = getNickname(accessor);
        return messageService.saveMessage(id, new SendMessageRequest(nickname, request.content()));
    }

    @MessageMapping("/chat.join/{roomId}")
    public void joinRoom(@DestinationVariable String roomId, SimpMessageHeaderAccessor accessor) {
        UUID id = UUID.fromString(roomId);
        String nickname = getNickname(accessor);
        participantService.joinRoom(id, nickname);

        eventListener.registerSession(accessor.getSessionId(), nickname, id);

        Map<String, Object> notification = Map.of("type", "JOIN", "nickname", nickname);
        messagingTemplate.convertAndSend("/topic/room." + roomId, notification);

        List<ParticipantResponse> participants = participantService.getParticipants(id);
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participants);
    }

    @MessageMapping("/chat.leave/{roomId}")
    public void leaveRoom(@DestinationVariable String roomId, SimpMessageHeaderAccessor accessor) {
        UUID id = UUID.fromString(roomId);
        String nickname = getNickname(accessor);
        participantService.leaveRoom(id, nickname);

        eventListener.unregisterSession(accessor.getSessionId());

        Map<String, Object> notification = Map.of("type", "LEAVE", "nickname", nickname);
        messagingTemplate.convertAndSend("/topic/room." + roomId, notification);

        List<ParticipantResponse> participants = participantService.getParticipants(id);
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participants);
    }
}
