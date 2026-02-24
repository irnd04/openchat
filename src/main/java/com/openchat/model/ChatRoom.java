package com.openchat.model;

import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("chat_rooms")
public class ChatRoom {

    @PrimaryKeyColumn(name = "bucket", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private int bucket;

    @PrimaryKeyColumn(name = "created_at", ordinal = 1, type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
    private Instant createdAt;

    @PrimaryKeyColumn(name = "room_id", ordinal = 2, type = PrimaryKeyType.CLUSTERED)
    private UUID roomId;

    @Column("room_name")
    private String roomName;

    @Column("created_by")
    private String createdBy;

    public ChatRoom() {}

    public ChatRoom(int bucket, Instant createdAt, UUID roomId, String roomName, String createdBy) {
        this.bucket = bucket;
        this.createdAt = createdAt;
        this.roomId = roomId;
        this.roomName = roomName;
        this.createdBy = createdBy;
    }

    public int getBucket() { return bucket; }
    public void setBucket(int bucket) { this.bucket = bucket; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public UUID getRoomId() { return roomId; }
    public void setRoomId(UUID roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
