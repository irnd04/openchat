package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("refresh_tokens")
public class RefreshToken implements Persistable<Long> {

    @Id
    private Long id;
    private String token;
    private Long userId;
    private Instant expiresAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    RefreshToken(Long id, String token, Long userId, Instant expiresAt) {
        this.id = id;
        this.token = token;
        this.userId = userId;
        this.expiresAt = expiresAt;
        this.isNew = false;
    }

    public static RefreshToken create(long id, String token, Long userId, Instant expiresAt) {
        RefreshToken rt = new RefreshToken(id, token, userId, expiresAt);
        rt.isNew = true;
        return rt;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public String getToken() { return token; }
    public Long getUserId() { return userId; }
    public Instant getExpiresAt() { return expiresAt; }
}
