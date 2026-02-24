package com.openchat.service;

import com.openchat.dto.ParticipantResponse;
import com.openchat.model.RoomById;
import com.openchat.model.RoomParticipant;
import com.openchat.model.RoomParticipantKey;
import com.openchat.model.UserRoom;
import com.openchat.repository.RoomByIdRepository;
import com.openchat.repository.RoomParticipantRepository;
import com.openchat.repository.UserRoomRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ParticipantService {

    private final RoomParticipantRepository participantRepository;
    private final UserRoomRepository userRoomRepository;
    private final RoomByIdRepository roomByIdRepository;

    public ParticipantService(RoomParticipantRepository participantRepository,
                              UserRoomRepository userRoomRepository,
                              RoomByIdRepository roomByIdRepository) {
        this.participantRepository = participantRepository;
        this.userRoomRepository = userRoomRepository;
        this.roomByIdRepository = roomByIdRepository;
    }

    public void joinRoom(UUID roomId, String nickname) {
        Instant now = Instant.now();

        RoomParticipantKey key = new RoomParticipantKey(roomId, nickname);
        RoomParticipant participant = new RoomParticipant(key, now);
        participantRepository.save(participant);

        Optional<RoomById> room = roomByIdRepository.findById(roomId);
        String roomName = room.map(RoomById::getRoomName).orElse("Unknown");

        UserRoom userRoom = new UserRoom(nickname, now, roomId, roomName);
        userRoomRepository.save(userRoom);
    }

    public void leaveRoom(UUID roomId, String nickname) {
        RoomParticipantKey key = new RoomParticipantKey(roomId, nickname);
        participantRepository.deleteById(key);

        // user_rooms에서도 삭제
        List<UserRoom> userRooms = userRoomRepository.findByNickname(nickname);
        for (UserRoom ur : userRooms) {
            if (ur.getRoomId().equals(roomId)) {
                userRoomRepository.deleteByNicknameAndJoinedAtAndRoomId(nickname, ur.getJoinedAt(), roomId);
                break;
            }
        }
    }

    public List<ParticipantResponse> getParticipants(UUID roomId) {
        return participantRepository.findByRoomId(roomId).stream()
                .map(p -> new ParticipantResponse(p.getKey().getNickname(), p.getJoinedAt()))
                .toList();
    }

    public boolean isParticipant(UUID roomId, String nickname) {
        RoomParticipantKey key = new RoomParticipantKey(roomId, nickname);
        return participantRepository.findById(key).isPresent();
    }

    public void removeAllParticipants(UUID roomId) {
        List<RoomParticipant> participants = participantRepository.findByRoomId(roomId);
        for (RoomParticipant p : participants) {
            String nickname = p.getKey().getNickname();
            // user_rooms 정리
            List<UserRoom> userRooms = userRoomRepository.findByNickname(nickname);
            for (UserRoom ur : userRooms) {
                if (ur.getRoomId().equals(roomId)) {
                    userRoomRepository.deleteByNicknameAndJoinedAtAndRoomId(nickname, ur.getJoinedAt(), roomId);
                    break;
                }
            }
        }
        // room_participants 전체 삭제
        participantRepository.deleteAll(participants);
    }
}
