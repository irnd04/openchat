package com.openchat.config;

import com.openchat.dto.ParticipantResponse;
import com.openchat.service.ParticipantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketEventListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketEventListener.class);

    private final ParticipantService participantService;
    private final SimpMessagingTemplate messagingTemplate;

    private final Map<String, SessionInfo> sessionMap = new ConcurrentHashMap<>();

    public WebSocketEventListener(ParticipantService participantService, SimpMessagingTemplate messagingTemplate) {
        this.participantService = participantService;
        this.messagingTemplate = messagingTemplate;
    }

    public void registerSession(String sessionId, String nickname, UUID roomId) {
        sessionMap.put(sessionId, new SessionInfo(nickname, roomId));
    }

    public void unregisterSession(String sessionId) {
        sessionMap.remove(sessionId);
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();

        SessionInfo info = sessionMap.remove(sessionId);
        if (info != null) {
            log.info("WebSocket disconnected: {} from room {}", info.nickname(), info.roomId());

            participantService.leaveRoom(info.roomId(), info.nickname());

            Map<String, Object> notification = Map.of("type", "LEAVE", "nickname", info.nickname());
            messagingTemplate.convertAndSend("/topic/room." + info.roomId(), notification);

            List<ParticipantResponse> participants = participantService.getParticipants(info.roomId());
            messagingTemplate.convertAndSend("/topic/room." + info.roomId() + ".participants", participants);
        }
    }

    private record SessionInfo(String nickname, UUID roomId) {}
}
