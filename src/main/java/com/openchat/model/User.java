package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("users")
public class User implements Persistable<String> {

    @Id
    private String nickname;
    private String password;
    private Instant createdAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    User(String nickname, String password, Instant createdAt) {
        this.nickname = nickname;
        this.password = password;
        this.createdAt = createdAt;
        this.isNew = false;
    }

    public User(String nickname, String password, Instant createdAt, boolean isNew) {
        this.nickname = nickname;
        this.password = password;
        this.createdAt = createdAt;
        this.isNew = isNew;
    }

    public static User create(String nickname, String password, Instant createdAt) {
        return new User(nickname, password, createdAt, true);
    }

    @Override
    public String getId() { return nickname; }

    @Override
    public boolean isNew() { return isNew; }

    public String getNickname() { return nickname; }
    public String getPassword() { return password; }
    public Instant getCreatedAt() { return createdAt; }
}
