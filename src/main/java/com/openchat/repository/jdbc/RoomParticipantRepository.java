package com.openchat.repository.jdbc;

import com.openchat.model.RoomParticipant;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoomParticipantRepository extends CrudRepository<RoomParticipant, Long> {

    @Query("SELECT * FROM room_participants WHERE room_id = :roomId")
    List<RoomParticipant> findByRoomId(@Param("roomId") UUID roomId);

    @Query("SELECT COUNT(*) > 0 FROM room_participants WHERE room_id = :roomId AND nickname = :nickname")
    boolean existsByRoomIdAndNickname(@Param("roomId") UUID roomId, @Param("nickname") String nickname);

    @Modifying
    @Query("DELETE FROM room_participants WHERE room_id = :roomId AND nickname = :nickname")
    void deleteByRoomIdAndNickname(@Param("roomId") UUID roomId, @Param("nickname") String nickname);
}
