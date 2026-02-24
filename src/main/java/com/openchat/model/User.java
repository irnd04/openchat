package com.openchat.model;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;

@Table("users")
public class User {

    @PrimaryKey("nickname")
    private String nickname;

    @Column("password")
    private String password;

    @Column("created_at")
    private Instant createdAt;

    public User() {}

    public User(String nickname, String password, Instant createdAt) {
        this.nickname = nickname;
        this.password = password;
        this.createdAt = createdAt;
    }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
