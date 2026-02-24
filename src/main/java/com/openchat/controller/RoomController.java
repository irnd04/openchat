package com.openchat.controller;

import com.openchat.dto.*;
import com.openchat.service.MessageService;
import com.openchat.service.ParticipantService;
import com.openchat.service.RoomService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final ParticipantService participantService;
    private final MessageService messageService;

    public RoomController(RoomService roomService, ParticipantService participantService, MessageService messageService) {
        this.roomService = roomService;
        this.participantService = participantService;
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@RequestBody CreateRoomRequest request, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        RoomResponse room = roomService.createRoom(new CreateRoomRequest(request.roomName(), nickname));
        return ResponseEntity.ok(room);
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> listRooms() {
        return ResponseEntity.ok(roomService.listRooms());
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<Void> joinRoom(@PathVariable UUID roomId, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        participantService.joinRoom(roomId, nickname);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roomId}/leave")
    public ResponseEntity<Void> leaveRoom(@PathVariable UUID roomId, HttpServletRequest httpRequest) {
        String nickname = (String) httpRequest.getAttribute("nickname");
        participantService.leaveRoom(roomId, nickname);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> deleteRoom(@PathVariable UUID roomId, HttpServletRequest httpRequest) {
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
    public ResponseEntity<List<ParticipantResponse>> getParticipants(@PathVariable UUID roomId) {
        return ResponseEntity.ok(participantService.getParticipants(roomId));
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<MessagePage> getMessages(
            @PathVariable UUID roomId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) String before) {
        return ResponseEntity.ok(messageService.getMessages(roomId, limit, before));
    }
}
