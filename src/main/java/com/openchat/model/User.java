package com.openchat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("users")
public class User implements Persistable<Long> {

    @Id
    private Long id;
    private String nickname;
    private String password;
    private Instant createdAt;

    @Transient
    private boolean isNew = true;

    @PersistenceCreator
    User(Long id, String nickname, String password, Instant createdAt) {
        this.id = id;
        this.nickname = nickname;
        this.password = password;
        this.createdAt = createdAt;
        this.isNew = false;
    }

    public static User create(long id, String nickname, String password, Instant createdAt) {
        User u = new User(id, nickname, password, createdAt);
        u.isNew = true;
        return u;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public String getNickname() { return nickname; }
    public String getPassword() { return password; }
    public Instant getCreatedAt() { return createdAt; }
}
