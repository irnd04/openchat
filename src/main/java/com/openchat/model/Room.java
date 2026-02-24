package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("rooms")
public class Room implements Persistable<UUID> {

    @Id
    private UUID roomId;
    private String name;
    private String createdBy;
    private Instant createdAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    Room(UUID roomId, String name, String createdBy, Instant createdAt) {
        this.roomId = roomId;
        this.name = name;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.isNew = false;
    }

    public Room(UUID roomId, String name, String createdBy, Instant createdAt, boolean isNew) {
        this.roomId = roomId;
        this.name = name;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.isNew = isNew;
    }

    public static Room create(UUID roomId, String name, String createdBy, Instant createdAt) {
        return new Room(roomId, name, createdBy, createdAt, true);
    }

    @Override
    public UUID getId() { return roomId; }

    @Override
    public boolean isNew() { return isNew; }

    public UUID getRoomId() { return roomId; }
    public String getName() { return name; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
