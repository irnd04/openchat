package com.openchat.repository.jdbc;

import com.openchat.model.Room;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends CrudRepository<Room, Long> {

    @Query("SELECT * FROM rooms ORDER BY created_at DESC")
    List<Room> findAllByOrderByCreatedAtDesc();
}
