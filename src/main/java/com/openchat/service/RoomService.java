package com.openchat.service;

import com.openchat.dto.CreateRoomRequest;
import com.openchat.dto.RoomResponse;
import com.openchat.model.Room;
import com.openchat.repository.jdbc.RoomRepository;
import io.hypersistence.tsid.TSID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ParticipantService participantService;
    private final TSID.Factory tsidFactory;

    public RoomService(RoomRepository roomRepository, ParticipantService participantService, TSID.Factory tsidFactory) {
        this.roomRepository = roomRepository;
        this.participantService = participantService;
        this.tsidFactory = tsidFactory;
    }

    public RoomResponse createRoom(CreateRoomRequest request) {
        Instant now = Instant.now();
        Room room = Room.create(tsidFactory.generate().toLong(), request.roomName(), request.nickname(), now);
        roomRepository.save(room);
        participantService.joinRoom(room.getId(), request.nickname());

        return new RoomResponse(room.getId(), request.roomName(), request.nickname(), now);
    }

    public List<RoomResponse> listRooms() {
        return roomRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(r -> new RoomResponse(r.getId(), r.getName(), r.getCreatedBy(), r.getCreatedAt()))
                .toList();
    }

    public List<RoomResponse> listMyRooms(String nickname) {
        return roomRepository.findRoomsByNickname(nickname).stream()
                .map(r -> new RoomResponse(r.getId(), r.getName(), r.getCreatedBy(), r.getCreatedAt()))
                .toList();
    }

    public Optional<RoomResponse> getRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .map(r -> new RoomResponse(r.getId(), r.getName(), r.getCreatedBy(), r.getCreatedAt()));
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        roomRepository.deleteById(roomId);
    }
}
