package com.openchat.service;

import com.openchat.dto.MessagePage;
import com.openchat.dto.MessageResponse;
import com.openchat.dto.SendMessageRequest;
import com.openchat.model.ChatMessage;
import com.openchat.model.ChatMessageKey;
import com.openchat.repository.cassandra.MessageRepository;
import com.datastax.oss.driver.api.core.uuid.Uuids;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MessageService {

    private static final int MAX_BUCKET_SCAN = 30;

    private final MessageRepository messageRepository;
    private final StringRedisTemplate redisTemplate;

    public MessageService(MessageRepository messageRepository, StringRedisTemplate redisTemplate) {
        this.messageRepository = messageRepository;
        this.redisTemplate = redisTemplate;
    }

    public static int computeBucket(Instant instant) {
        return (int) LocalDate.ofInstant(instant, ZoneOffset.UTC).toEpochDay();
    }

    public MessageResponse saveMessage(long roomId, SendMessageRequest request) {
        Instant now = Instant.now();
        int bucket = computeBucket(now);
        UUID messageId = Uuids.timeBased();

        Long seq = redisTemplate.opsForValue().increment("room:" + roomId + ":seq");

        ChatMessageKey key = new ChatMessageKey(roomId, bucket, messageId);
        ChatMessage message = new ChatMessage(key, request.sender(), request.content(), now, seq);
        messageRepository.save(message);

        return new MessageResponse(messageId, request.sender(), request.content(), now, seq, 0);
    }

    public MessagePage getMessages(long roomId, int limit, String cursor) {
        int startBucket;
        UUID beforeMessageId;

        if (cursor != null) {
            int sep = cursor.indexOf('_');
            startBucket = Integer.parseInt(cursor.substring(0, sep));
            beforeMessageId = UUID.fromString(cursor.substring(sep + 1));
        } else {
            startBucket = computeBucket(Instant.now());
            beforeMessageId = null;
        }

        List<MessageResponse> messages = new ArrayList<>();

        for (int i = 0; i < MAX_BUCKET_SCAN && messages.size() < limit; i++) {
            int bucket = startBucket - i;
            int remaining = limit - messages.size();

            List<ChatMessage> found;
            if (i == 0 && beforeMessageId != null) {
                found = messageRepository.findByRoomIdAndBucketBefore(roomId, bucket, beforeMessageId, remaining);
            } else {
                found = messageRepository.findByRoomIdAndBucket(roomId, bucket, remaining);
            }

            for (ChatMessage m : found) {
                messages.add(new MessageResponse(
                        m.getKey().getMessageId(),
                        m.getSender(),
                        m.getContent(),
                        m.getCreatedAt(),
                        m.getSeq(),
                        0
                ));
            }
        }

        String nextCursor = null;
        if (messages.size() == limit) {
            MessageResponse last = messages.getLast();
            int lastBucket = computeBucket(last.createdAt());
            nextCursor = lastBucket + "_" + last.messageId();
        }

        return new MessagePage(messages, nextCursor);
    }
}
