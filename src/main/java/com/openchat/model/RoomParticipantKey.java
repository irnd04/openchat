package com.openchat.model;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

import java.util.Objects;
import java.util.UUID;

@PrimaryKeyClass
public class RoomParticipantKey {

    @PrimaryKeyColumn(name = "room_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private UUID roomId;

    @PrimaryKeyColumn(name = "nickname", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private String nickname;

    public RoomParticipantKey() {}

    public RoomParticipantKey(UUID roomId, String nickname) {
        this.roomId = roomId;
        this.nickname = nickname;
    }

    public UUID getRoomId() { return roomId; }
    public void setRoomId(UUID roomId) { this.roomId = roomId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RoomParticipantKey that)) return false;
        return Objects.equals(roomId, that.roomId) && Objects.equals(nickname, that.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomId, nickname);
    }
}
