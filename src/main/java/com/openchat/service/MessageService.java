package com.openchat.service;

import com.openchat.dto.MessageResponse;
import com.openchat.dto.SendMessageRequest;
import com.openchat.model.ChatMessage;
import com.openchat.model.ChatMessageKey;
import com.openchat.repository.cassandra.MessageRepository;
import com.datastax.oss.driver.api.core.uuid.Uuids;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public static int computeBucket(Instant instant) {
        return (int) LocalDate.ofInstant(instant, ZoneOffset.UTC).toEpochDay();
    }

    public MessageResponse saveMessage(UUID roomId, SendMessageRequest request) {
        Instant now = Instant.now();
        int bucket = computeBucket(now);
        UUID messageId = Uuids.timeBased();

        ChatMessageKey key = new ChatMessageKey(roomId, bucket, messageId);
        ChatMessage message = new ChatMessage(key, request.sender(), request.content(), now);
        messageRepository.save(message);

        return new MessageResponse(messageId, request.sender(), request.content(), now);
    }

    public List<MessageResponse> getMessages(UUID roomId, int limit) {
        int todayBucket = computeBucket(Instant.now());
        List<MessageResponse> messages = new ArrayList<>();

        for (int i = 0; i <= 7 && messages.size() < limit; i++) {
            int bucket = todayBucket - i;
            int remaining = limit - messages.size();
            List<ChatMessage> found = messageRepository.findByRoomIdAndBucket(roomId, bucket, remaining);
            for (ChatMessage m : found) {
                messages.add(new MessageResponse(
                        m.getKey().getMessageId(),
                        m.getSender(),
                        m.getContent(),
                        m.getCreatedAt()
                ));
            }
        }
        return messages;
    }
}
