package com.openchat.repository;

import com.openchat.model.RoomById;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RoomByIdRepository extends CassandraRepository<RoomById, UUID> {
}
