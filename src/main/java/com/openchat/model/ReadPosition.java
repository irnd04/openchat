package com.openchat.model;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;

@Table("read_positions")
public class ReadPosition {

    @PrimaryKeyColumn(name = "user_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private long userId;

    @PrimaryKeyColumn(name = "room_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private long roomId;

    @Column("last_seq")
    private long lastSeq;

    @Column("updated_at")
    private Instant updatedAt;

    public ReadPosition() {}

    public ReadPosition(long userId, long roomId, long lastSeq, Instant updatedAt) {
        this.userId = userId;
        this.roomId = roomId;
        this.lastSeq = lastSeq;
        this.updatedAt = updatedAt;
    }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getRoomId() { return roomId; }
    public void setRoomId(long roomId) { this.roomId = roomId; }
    public long getLastSeq() { return lastSeq; }
    public void setLastSeq(long lastSeq) { this.lastSeq = lastSeq; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
