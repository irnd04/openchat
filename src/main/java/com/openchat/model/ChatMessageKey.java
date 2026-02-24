package com.openchat.model;

import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

import java.util.UUID;

@PrimaryKeyClass
public class ChatMessageKey {

    @PrimaryKeyColumn(name = "room_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private UUID roomId;

    @PrimaryKeyColumn(name = "bucket", ordinal = 1, type = PrimaryKeyType.PARTITIONED)
    private int bucket;

    @PrimaryKeyColumn(name = "message_id", ordinal = 2, type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
    private UUID messageId;

    public ChatMessageKey() {}

    public ChatMessageKey(UUID roomId, int bucket, UUID messageId) {
        this.roomId = roomId;
        this.bucket = bucket;
        this.messageId = messageId;
    }

    public UUID getRoomId() { return roomId; }
    public void setRoomId(UUID roomId) { this.roomId = roomId; }
    public int getBucket() { return bucket; }
    public void setBucket(int bucket) { this.bucket = bucket; }
    public UUID getMessageId() { return messageId; }
    public void setMessageId(UUID messageId) { this.messageId = messageId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChatMessageKey that)) return false;
        return bucket == that.bucket &&
                java.util.Objects.equals(roomId, that.roomId) &&
                java.util.Objects.equals(messageId, that.messageId);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(roomId, bucket, messageId);
    }
}
