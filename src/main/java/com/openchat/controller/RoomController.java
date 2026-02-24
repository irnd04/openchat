package com.openchat.controller;

import com.openchat.dto.*;
import com.openchat.service.MessageService;
import com.openchat.service.ParticipantService;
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
    private final SimpMessagingTemplate messagingTemplate;

    public RoomController(RoomService roomService, ParticipantService participantService,
                          MessageService messageService, SimpMessagingTemplate messagingTemplate) {
        this.roomService = roomService;
        this.participantService = participantService;
        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@RequestBody CreateRoomRequest request, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        RoomResponse room = roomService.createRoom(new CreateRoomRequest(request.roomName(), nickname));
        return ResponseEntity.ok(room);
    }

    @GetMapping("/my")
    public ResponseEntity<List<RoomResponse>> listMyRooms(HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        return ResponseEntity.ok(roomService.listMyRooms(nickname));
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> listRooms() {
        return ResponseEntity.ok(roomService.listRooms());
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<RoomResponse> joinRoom(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        participantService.joinRoom(roomId, nickname);

        messagingTemplate.convertAndSend("/topic/room." + roomId, Map.of("type", "JOIN", "nickname", nickname));
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participantService.getParticipants(roomId));

        return ResponseEntity.ok(roomService.getRoom(roomId).orElse(null));
    }

    @DeleteMapping("/{roomId}/leave")
    public ResponseEntity<Void> leaveRoom(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        participantService.leaveRoom(roomId, nickname);

        messagingTemplate.convertAndSend("/topic/room." + roomId, Map.of("type", "LEAVE", "nickname", nickname));
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".participants", participantService.getParticipants(roomId));

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long roomId, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        var room = roomService.getRoom(roomId);
        if (room.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!room.get().createdBy().equals(nickname)) {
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

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<MessagePage> getMessages(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) String before) {
        return ResponseEntity.ok(messageService.getMessages(roomId, limit, before));
    }
}
