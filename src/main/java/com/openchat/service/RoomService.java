package com.openchat.service;

import com.openchat.dto.RoomResponse;
import com.openchat.model.Room;
import com.openchat.repository.jdbc.RoomRepository;
import io.hypersistence.tsid.TSID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ParticipantService participantService;
    private final ReadPositionService readPositionService;
    private final TSID.Factory tsidFactory;

    public RoomService(RoomRepository roomRepository, ParticipantService participantService,
                       ReadPositionService readPositionService, TSID.Factory tsidFactory) {
        this.roomRepository = roomRepository;
        this.participantService = participantService;
        this.readPositionService = readPositionService;
        this.tsidFactory = tsidFactory;
    }

    public RoomResponse createRoom(Long userId, String nickname, String roomName) {
        Instant now = Instant.now();
        Room room = Room.create(tsidFactory.generate().toLong(), roomName, userId, nickname, now);
        roomRepository.save(room);
        participantService.joinRoom(room.getId(), userId, nickname);

        return new RoomResponse(room.getId(), roomName, userId, nickname, now, 0);
    }

    public List<RoomResponse> listRooms() {
        return roomRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(r -> new RoomResponse(r.getId(), r.getName(), r.getCreatedById(), r.getCreatedBy(), r.getCreatedAt(), 0))
                .toList();
    }

    public List<RoomResponse> listMyRooms(Long userId) {
        List<Room> rooms = roomRepository.findRoomsByUserId(userId);
        List<Long> roomIds = rooms.stream().map(Room::getId).toList();
        Map<Long, Long> unreadCounts = readPositionService.getUnreadCounts(userId, roomIds);

        return rooms.stream()
                .map(r -> new RoomResponse(r.getId(), r.getName(), r.getCreatedById(), r.getCreatedBy(),
                        r.getCreatedAt(), unreadCounts.getOrDefault(r.getId(), 0L)))
                .toList();
    }

    public Optional<RoomResponse> getRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .map(r -> new RoomResponse(r.getId(), r.getName(), r.getCreatedById(), r.getCreatedBy(), r.getCreatedAt(), 0));
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        List<Long> userIds = participantService.getParticipants(roomId).stream()
                .map(p -> p.userId())
                .toList();
        readPositionService.deleteForRoom(roomId, userIds);
        roomRepository.deleteById(roomId);
    }
}
