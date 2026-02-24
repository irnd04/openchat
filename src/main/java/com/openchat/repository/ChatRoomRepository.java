package com.openchat.repository;

import com.openchat.model.ChatRoom;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatRoomRepository extends CassandraRepository<ChatRoom, UUID> {

    @Query("SELECT * FROM chat_rooms WHERE bucket = ?0")
    List<ChatRoom> findByBucket(int bucket);
}
