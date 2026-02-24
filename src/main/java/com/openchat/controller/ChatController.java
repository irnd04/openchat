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

    @MessageMapping("/chat.sendMessage/{roomId}")
    @SendTo("/topic/room.{roomId}")
    public MessageResponse sendMessage(@DestinationVariable String roomId, SendMessageRequest request) {
        UUID id = UUID.fromString(roomId);
        return messageService.saveMessage(id, request);
    }

    @MessageMapping("/chat.join/{roomId}")
    public void joinRoom(@DestinationVariable String roomId, Map<String, String> payload,
                         SimpMessageHeaderAccessor headerAccessor) {
        UUID id = UUID.fromString(roomId);
        String nickname = payload.get("nickname");
        participantService.joinRoom(id, nickname);

        // 세션 등록 (연결 끊김 감지용)
        eventListener.registerSession(headerAccessor.getSessionId(), nickname, id);

        // 입장 알림 메시지 브로드캐스트
        Map<String, Object> notification = Map.of(
                "type", "JOIN",
                "nickname", nickname
        );
        messagingTemplate.convertAndSend("/topic/room." + roomId, notification);

        // 참여자 목록 갱신
        List<ParticipantResponse> participants = participantService.getParticipants(id);
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participants);
    }

    @MessageMapping("/chat.leave/{roomId}")
    public void leaveRoom(@DestinationVariable String roomId, Map<String, String> payload,
                          SimpMessageHeaderAccessor headerAccessor) {
        UUID id = UUID.fromString(roomId);
        String nickname = payload.get("nickname");
        participantService.leaveRoom(id, nickname);

        // 세션 해제
        eventListener.unregisterSession(headerAccessor.getSessionId());

        // 퇴장 알림 메시지 브로드캐스트
        Map<String, Object> notification = Map.of(
                "type", "LEAVE",
                "nickname", nickname
        );
        messagingTemplate.convertAndSend("/topic/room." + roomId, notification);

        // 참여자 목록 갱신
        List<ParticipantResponse> participants = participantService.getParticipants(id);
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participants);
    }
}
