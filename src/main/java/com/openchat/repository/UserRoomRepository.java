package com.openchat.repository;

import com.openchat.model.UserRoom;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRoomRepository extends CassandraRepository<UserRoom, String> {

    @Query("SELECT * FROM user_rooms WHERE nickname = ?0")
    List<UserRoom> findByNickname(String nickname);

    @Query("DELETE FROM user_rooms WHERE nickname = ?0 AND joined_at = ?1 AND room_id = ?2")
    void deleteByNicknameAndJoinedAtAndRoomId(String nickname, java.time.Instant joinedAt, UUID roomId);
}
