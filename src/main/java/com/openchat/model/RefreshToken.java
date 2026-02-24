package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("refresh_tokens")
public class RefreshToken implements Persistable<String> {

    @Id
    private String token;
    private String nickname;
    private Instant expiresAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    RefreshToken(String token, String nickname, Instant expiresAt) {
        this.token = token;
        this.nickname = nickname;
        this.expiresAt = expiresAt;
        this.isNew = false;
    }

    public RefreshToken(String token, String nickname, Instant expiresAt, boolean isNew) {
        this.token = token;
        this.nickname = nickname;
        this.expiresAt = expiresAt;
        this.isNew = isNew;
    }

    public static RefreshToken create(String token, String nickname, Instant expiresAt) {
        return new RefreshToken(token, nickname, expiresAt, true);
    }

    @Override
    public String getId() { return token; }

    @Override
    public boolean isNew() { return isNew; }

    public String getToken() { return token; }
    public String getNickname() { return nickname; }
    public Instant getExpiresAt() { return expiresAt; }
}
