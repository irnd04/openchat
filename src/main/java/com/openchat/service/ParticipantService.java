package com.openchat.service;

import com.openchat.dto.ParticipantResponse;
import com.openchat.model.RoomParticipant;
import com.openchat.repository.jdbc.RoomParticipantRepository;
import io.hypersistence.tsid.TSID;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ParticipantService {

    private final RoomParticipantRepository participantRepository;
    private final TSID.Factory tsidFactory;

    public ParticipantService(RoomParticipantRepository participantRepository, TSID.Factory tsidFactory) {
        this.participantRepository = participantRepository;
        this.tsidFactory = tsidFactory;
    }

    public void joinRoom(Long roomId, Long userId, String nickname) {
        if (participantRepository.countByRoomIdAndUserId(roomId, userId) > 0) {
            return;
        }
        RoomParticipant participant = RoomParticipant.create(tsidFactory.generate().toLong(), roomId, userId, nickname, Instant.now());
        participantRepository.save(participant);
    }

    public void leaveRoom(Long roomId, Long userId) {
        participantRepository.deleteByRoomIdAndUserId(roomId, userId);
    }

    public List<ParticipantResponse> getParticipants(Long roomId) {
        return participantRepository.findByRoomId(roomId).stream()
                .map(p -> new ParticipantResponse(p.getUserId(), p.getNickname(), p.getJoinedAt()))
                .toList();
    }

    public boolean isParticipant(Long roomId, Long userId) {
        return participantRepository.countByRoomIdAndUserId(roomId, userId) > 0;
    }
}
