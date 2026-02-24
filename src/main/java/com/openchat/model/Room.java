package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("rooms")
public class Room implements Persistable<Long> {

    @Id
    private Long id;
    private String name;
    private String createdBy;
    private Instant createdAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    Room(Long id, String name, String createdBy, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.isNew = false;
    }

    public static Room create(long id, String name, String createdBy, Instant createdAt) {
        Room r = new Room(id, name, createdBy, createdAt);
        r.isNew = true;
        return r;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public String getName() { return name; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
