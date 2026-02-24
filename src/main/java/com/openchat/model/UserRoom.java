package com.openchat.model;

import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("user_rooms")
public class UserRoom {

    @PrimaryKeyColumn(name = "nickname", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private String nickname;

    @PrimaryKeyColumn(name = "joined_at", ordinal = 1, type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
    private Instant joinedAt;

    @PrimaryKeyColumn(name = "room_id", ordinal = 2, type = PrimaryKeyType.CLUSTERED)
    private UUID roomId;

    @Column("room_name")
    private String roomName;

    public UserRoom() {}

    public UserRoom(String nickname, Instant joinedAt, UUID roomId, String roomName) {
        this.nickname = nickname;
        this.joinedAt = joinedAt;
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }
    public UUID getRoomId() { return roomId; }
    public void setRoomId(UUID roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
}
