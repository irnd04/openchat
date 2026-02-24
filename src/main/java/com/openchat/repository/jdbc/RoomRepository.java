package com.openchat.repository.jdbc;

import com.openchat.model.Room;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface RoomRepository extends CrudRepository<Room, Long> {

    @Query("SELECT * FROM rooms ORDER BY created_at DESC")
    List<Room> findAllByOrderByCreatedAtDesc();

    @Query("SELECT r.* FROM rooms r JOIN room_participants rp ON r.id = rp.room_id WHERE rp.nickname = :nickname ORDER BY r.created_at DESC")
    List<Room> findRoomsByNickname(@Param("nickname") String nickname);
}
