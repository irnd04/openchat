package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("room_participants")
public class RoomParticipant {

    @Id
    private Long id;
    private UUID roomId;
    private String nickname;
    private Instant joinedAt;

    public RoomParticipant() {}

    public RoomParticipant(UUID roomId, String nickname, Instant joinedAt) {
        this.roomId = roomId;
        this.nickname = nickname;
        this.joinedAt = joinedAt;
    }

    public Long getId() { return id; }
    public UUID getRoomId() { return roomId; }
    public String getNickname() { return nickname; }
    public Instant getJoinedAt() { return joinedAt; }
}
