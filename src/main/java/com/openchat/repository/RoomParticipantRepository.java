package com.openchat.repository;

import com.openchat.model.RoomParticipant;
import com.openchat.model.RoomParticipantKey;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoomParticipantRepository extends CassandraRepository<RoomParticipant, RoomParticipantKey> {

    @Query("SELECT * FROM room_participants WHERE room_id = ?0")
    List<RoomParticipant> findByRoomId(UUID roomId);
}
