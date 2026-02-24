package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("room_participants")
public class RoomParticipant implements Persistable<Long> {

    @Id
    private Long id;
    private Long roomId;
    private Long userId;
    private String nickname;
    private Instant joinedAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    RoomParticipant(Long id, Long roomId, Long userId, String nickname, Instant joinedAt) {
        this.id = id;
        this.roomId = roomId;
        this.userId = userId;
        this.nickname = nickname;
        this.joinedAt = joinedAt;
        this.isNew = false;
    }

    public static RoomParticipant create(long id, Long roomId, Long userId, String nickname, Instant joinedAt) {
        RoomParticipant p = new RoomParticipant(id, roomId, userId, nickname, joinedAt);
        p.isNew = true;
        return p;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public Long getRoomId() { return roomId; }
    public Long getUserId() { return userId; }
    public String getNickname() { return nickname; }
    public Instant getJoinedAt() { return joinedAt; }
}
