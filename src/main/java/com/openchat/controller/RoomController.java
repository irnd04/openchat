package com.openchat.controller;

import com.openchat.dto.*;
import com.openchat.service.MessageService;
import com.openchat.service.ParticipantService;
import com.openchat.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    public ResponseEntity<RoomResponse> createRoom(@RequestBody CreateRoomRequest request) {
        RoomResponse room = roomService.createRoom(request);
        return ResponseEntity.ok(room);
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> listRooms() {
        return ResponseEntity.ok(roomService.listRooms());
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<Void> joinRoom(@PathVariable UUID roomId, @RequestBody JoinRoomRequest request) {
        participantService.joinRoom(roomId, request.nickname());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roomId}/leave")
    public ResponseEntity<Void> leaveRoom(@PathVariable UUID roomId, @RequestParam String nickname) {
        participantService.leaveRoom(roomId, nickname);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{roomId}/participants")
    public ResponseEntity<List<ParticipantResponse>> getParticipants(@PathVariable UUID roomId) {
        return ResponseEntity.ok(participantService.getParticipants(roomId));
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @PathVariable UUID roomId,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(messageService.getMessages(roomId, limit));
    }
}
