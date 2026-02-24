package com.openchat.model;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;

@Table("room_participants")
public class RoomParticipant {

    @PrimaryKey
    private RoomParticipantKey key;

    @Column("joined_at")
    private Instant joinedAt;

    public RoomParticipant() {}

    public RoomParticipant(RoomParticipantKey key, Instant joinedAt) {
        this.key = key;
        this.joinedAt = joinedAt;
    }

    public RoomParticipantKey getKey() { return key; }
    public void setKey(RoomParticipantKey key) { this.key = key; }
    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }
}
