package com.openchat.service;

import com.openchat.dto.CreateRoomRequest;
import com.openchat.dto.RoomResponse;
import com.openchat.model.ChatRoom;
import com.openchat.model.RoomById;
import com.openchat.repository.ChatRoomRepository;
import com.openchat.repository.RoomByIdRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final RoomByIdRepository roomByIdRepository;

    public RoomService(ChatRoomRepository chatRoomRepository, RoomByIdRepository roomByIdRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.roomByIdRepository = roomByIdRepository;
    }

    public static int computeBucket(Instant instant) {
        return (int) LocalDate.ofInstant(instant, ZoneOffset.UTC).toEpochDay();
    }

    public RoomResponse createRoom(CreateRoomRequest request) {
        UUID roomId = UUID.randomUUID();
        Instant now = Instant.now();
        int bucket = computeBucket(now);

        ChatRoom chatRoom = new ChatRoom(bucket, now, roomId, request.roomName(), request.nickname());
        chatRoomRepository.save(chatRoom);

        RoomById roomById = new RoomById(roomId, request.roomName(), request.nickname(), now);
        roomByIdRepository.save(roomById);

        return new RoomResponse(roomId, request.roomName(), request.nickname(), now);
    }

    public List<RoomResponse> listRooms() {
        int todayBucket = computeBucket(Instant.now());
        List<RoomResponse> rooms = new ArrayList<>();

        // 최근 30일 버킷 조회
        for (int i = 0; i <= 30; i++) {
            int bucket = todayBucket - i;
            List<ChatRoom> found = chatRoomRepository.findByBucket(bucket);
            for (ChatRoom r : found) {
                rooms.add(new RoomResponse(r.getRoomId(), r.getRoomName(), r.getCreatedBy(), r.getCreatedAt()));
            }
        }
        return rooms;
    }

    public Optional<RoomResponse> getRoom(UUID roomId) {
        return roomByIdRepository.findById(roomId)
                .map(r -> new RoomResponse(r.getRoomId(), r.getRoomName(), r.getCreatedBy(), r.getCreatedAt()));
    }
}
