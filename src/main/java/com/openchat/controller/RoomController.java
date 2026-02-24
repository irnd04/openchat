package com.openchat.controller;

import com.openchat.dto.*;
import com.openchat.service.MessageService;
import com.openchat.service.ParticipantService;
import com.openchat.service.ReadPositionService;
import com.openchat.service.RoomService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final ParticipantService participantService;
    private final MessageService messageService;
    private final ReadPositionService readPositionService;
    private final SimpMessagingTemplate messagingTemplate;

    public RoomController(RoomService roomService, ParticipantService participantService,
                          MessageService messageService, ReadPositionService readPositionService,
                          SimpMessagingTemplate messagingTemplate) {
        this.roomService = roomService;
        this.participantService = participantService;
        this.messageService = messageService;
        this.readPositionService = readPositionService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@RequestBody CreateRoomRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        String nickname = (String) httpRequest.getAttribute("nickname");
        RoomResponse room = roomService.createRoom(userId, nickname, request.roomName());
        return ResponseEntity.ok(room);
    }

    @GetMapping("/my")
    public ResponseEntity<List<RoomResponse>> listMyRooms(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return ResponseEntity.ok(roomService.listMyRooms(userId));
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> listRooms() {
        return ResponseEntity.ok(roomService.listRooms());
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<RoomResponse> joinRoom(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        String nickname = (String) httpRequest.getAttribute("nickname");
        participantService.joinRoom(roomId, userId, nickname);

        messagingTemplate.convertAndSend("/topic/room." + roomId, Map.of("type", "JOIN", "nickname", nickname));
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participantService.getParticipants(roomId));

        return ResponseEntity.ok(roomService.getRoom(roomId).orElse(null));
    }

    @DeleteMapping("/{roomId}/leave")
    public ResponseEntity<Void> leaveRoom(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        String nickname = (String) httpRequest.getAttribute("nickname");
        participantService.leaveRoom(roomId, userId);

        messagingTemplate.convertAndSend("/topic/room." + roomId, Map.of("type", "LEAVE", "nickname", nickname));
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participantService.getParticipants(roomId));

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        var room = roomService.getRoom(roomId);
        if (room.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!room.get().createdById().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "방 생성자만 삭제할 수 있습니다."));
        }
        roomService.deleteRoom(roomId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{roomId}/participants")
    public ResponseEntity<List<ParticipantResponse>> getParticipants(@PathVariable Long roomId) {
        return ResponseEntity.ok(participantService.getParticipants(roomId));
    }

    @PostMapping("/{roomId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        long seq = readPositionService.markAsRead(userId, roomId);
        // STOMP으로 읽음 이벤트 broadcast
        messagingTemplate.convertAndSend("/topic/room." + roomId,
                Map.of("type", "READ", "userId", String.valueOf(userId), "seq", seq));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<MessagePage> getMessages(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) String before) {
        MessagePage page = messageService.getMessages(roomId, limit, before);

        // 참여자 수 + read_positions로 메시지별 unreadCount 계산
        int participantCount = participantService.getParticipants(roomId).size();
        List<Long> seqs = page.messages().stream()
                .map(MessageResponse::seq)
                .filter(s -> s != null)
                .toList();
        Map<Long, Integer> unreadMap = readPositionService.getMessageUnreadCounts(roomId, participantCount, seqs);

        List<MessageResponse> enriched = page.messages().stream()
                .map(m -> new MessageResponse(m.messageId(), m.sender(), m.content(), m.createdAt(), m.seq(),
                        m.seq() != null ? unreadMap.getOrDefault(m.seq(), 0) : 0))
                .toList();

        return ResponseEntity.ok(new MessagePage(enriched, page.nextCursor()));
    }
}
