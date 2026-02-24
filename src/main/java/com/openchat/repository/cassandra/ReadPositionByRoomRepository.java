package com.openchat.repository.cassandra;

import com.openchat.model.ReadPositionByRoom;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReadPositionByRoomRepository extends CassandraRepository<ReadPositionByRoom, Long> {

    @Query("SELECT * FROM read_positions_by_room WHERE room_id = ?0")
    List<ReadPositionByRoom> findByRoomId(long roomId);

    @Query("DELETE FROM read_positions_by_room WHERE room_id = ?0 AND user_id = ?1")
    void deleteByRoomIdAndUserId(long roomId, long userId);

    @Query("DELETE FROM read_positions_by_room WHERE room_id = ?0")
    void deleteByRoomId(long roomId);
}
