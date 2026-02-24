package com.openchat.repository.cassandra;

import com.openchat.model.ReadPosition;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReadPositionRepository extends CassandraRepository<ReadPosition, Long> {

    @Query("SELECT * FROM read_positions WHERE user_id = ?0")
    List<ReadPosition> findByUserId(long userId);

    @Query("SELECT * FROM read_positions WHERE user_id = ?0 AND room_id = ?1")
    Optional<ReadPosition> findByUserIdAndRoomId(long userId, long roomId);

    @Query("DELETE FROM read_positions WHERE user_id = ?0 AND room_id = ?1")
    void deleteByUserIdAndRoomId(long userId, long roomId);
}
