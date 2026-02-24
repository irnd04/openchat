package com.openchat.repository.cassandra;

import com.openchat.model.ChatMessage;
import com.openchat.model.ChatMessageKey;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends CassandraRepository<ChatMessage, ChatMessageKey> {

    @Query("SELECT * FROM messages_by_room WHERE room_id = ?0 AND bucket = ?1 LIMIT ?2")
    List<ChatMessage> findByRoomIdAndBucket(long roomId, int bucket, int limit);

    @Query("SELECT * FROM messages_by_room WHERE room_id = ?0 AND bucket = ?1 AND message_id < ?2 LIMIT ?3")
    List<ChatMessage> findByRoomIdAndBucketBefore(long roomId, int bucket, UUID beforeMessageId, int limit);
}
