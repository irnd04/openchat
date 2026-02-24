package com.openchat.model;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;

@Table("messages_by_room")
public class ChatMessage {

    @PrimaryKey
    private ChatMessageKey key;

    @Column("sender")
    private String sender;

    @Column("content")
    private String content;

    @Column("created_at")
    private Instant createdAt;

    @Column("seq")
    private Long seq;

    public ChatMessage() {}

    public ChatMessage(ChatMessageKey key, String sender, String content, Instant createdAt, Long seq) {
        this.key = key;
        this.sender = sender;
        this.content = content;
        this.createdAt = createdAt;
        this.seq = seq;
    }

    public ChatMessageKey getKey() { return key; }
    public void setKey(ChatMessageKey key) { this.key = key; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Long getSeq() { return seq; }
    public void setSeq(Long seq) { this.seq = seq; }
}
