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
    private String nickname;
    private Instant expiresAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    RefreshToken(Long id, String token, String nickname, Instant expiresAt) {
        this.id = id;
        this.token = token;
        this.nickname = nickname;
        this.expiresAt = expiresAt;
        this.isNew = false;
    }

    public static RefreshToken create(long id, String token, String nickname, Instant expiresAt) {
        RefreshToken rt = new RefreshToken(id, token, nickname, expiresAt);
        rt.isNew = true;
        return rt;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public String getToken() { return token; }
    public String getNickname() { return nickname; }
    public Instant getExpiresAt() { return expiresAt; }
}
