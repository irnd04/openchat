package com.openchat.service;

import com.openchat.dto.MessageResponse;
import com.openchat.dto.SendMessageRequest;
import com.openchat.model.ChatMessage;
import com.openchat.model.ChatMessageKey;
import com.openchat.repository.MessageRepository;
import com.datastax.oss.driver.api.core.uuid.Uuids;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public MessageResponse saveMessage(UUID roomId, SendMessageRequest request) {
        Instant now = Instant.now();
        int bucket = RoomService.computeBucket(now);
        UUID messageId = Uuids.timeBased();

        ChatMessageKey key = new ChatMessageKey(roomId, bucket, messageId);
        ChatMessage message = new ChatMessage(key, request.sender(), request.content(), now);
        messageRepository.save(message);

        return new MessageResponse(messageId, request.sender(), request.content(), now);
    }

    public List<MessageResponse> getMessages(UUID roomId, int limit) {
        int todayBucket = RoomService.computeBucket(Instant.now());
        List<MessageResponse> messages = new ArrayList<>();

        // 여러 버킷에서 메시지 수집 (최근 7일)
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
