package com.openchat.service;

import com.openchat.dto.CreateRoomRequest;
import com.openchat.dto.RoomResponse;
import com.openchat.model.Room;
import com.openchat.repository.jdbc.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public RoomResponse createRoom(CreateRoomRequest request) {
        UUID roomId = UUID.randomUUID();
        Instant now = Instant.now();

        Room room = Room.create(roomId, request.roomName(), request.nickname(), now);
        roomRepository.save(room);

        return new RoomResponse(roomId, request.roomName(), request.nickname(), now);
    }

    public List<RoomResponse> listRooms() {
        return roomRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(r -> new RoomResponse(r.getRoomId(), r.getName(), r.getCreatedBy(), r.getCreatedAt()))
                .toList();
    }

    public Optional<RoomResponse> getRoom(UUID roomId) {
        return roomRepository.findById(roomId)
                .map(r -> new RoomResponse(r.getRoomId(), r.getName(), r.getCreatedBy(), r.getCreatedAt()));
    }

    @Transactional
    public void deleteRoom(UUID roomId) {
        roomRepository.deleteById(roomId);
    }
}
