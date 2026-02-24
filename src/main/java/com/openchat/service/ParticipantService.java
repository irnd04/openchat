package com.openchat.service;

import com.openchat.dto.ParticipantResponse;
import com.openchat.model.RoomParticipant;
import com.openchat.repository.jdbc.RoomParticipantRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ParticipantService {

    private final RoomParticipantRepository participantRepository;

    public ParticipantService(RoomParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    public void joinRoom(UUID roomId, String nickname) {
        RoomParticipant participant = new RoomParticipant(roomId, nickname, Instant.now());
        participantRepository.save(participant);
    }

    public void leaveRoom(UUID roomId, String nickname) {
        participantRepository.deleteByRoomIdAndNickname(roomId, nickname);
    }

    public List<ParticipantResponse> getParticipants(UUID roomId) {
        return participantRepository.findByRoomId(roomId).stream()
                .map(p -> new ParticipantResponse(p.getNickname(), p.getJoinedAt()))
                .toList();
    }

    public boolean isParticipant(UUID roomId, String nickname) {
        return participantRepository.existsByRoomIdAndNickname(roomId, nickname);
    }
}
