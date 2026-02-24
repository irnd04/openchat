package com.openchat.service;

import com.openchat.model.ReadPosition;
import com.openchat.repository.cassandra.ReadPositionRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class ReadPositionService {

    private final ReadPositionRepository readPositionRepository;
    private final StringRedisTemplate redisTemplate;

    public ReadPositionService(ReadPositionRepository readPositionRepository, StringRedisTemplate redisTemplate) {
        this.readPositionRepository = readPositionRepository;
        this.redisTemplate = redisTemplate;
    }

    public void markAsRead(long userId, long roomId) {
        String maxSeqStr = redisTemplate.opsForValue().get("room:" + roomId + ":seq");
        long maxSeq = maxSeqStr != null ? Long.parseLong(maxSeqStr) : 0;

        ReadPosition position = new ReadPosition(userId, roomId, maxSeq, Instant.now());
        readPositionRepository.save(position);
    }

    public void deleteForRoom(long roomId, List<Long> userIds) {
        for (long userId : userIds) {
            readPositionRepository.deleteByUserIdAndRoomId(userId, roomId);
        }
        redisTemplate.delete("room:" + roomId + ":seq");
    }

    public Map<Long, Long> getUnreadCounts(long userId, List<Long> roomIds) {
        if (roomIds.isEmpty()) {
            return Collections.emptyMap();
        }

        // Redis에서 각 방의 maxSeq 일괄 조회
        List<String> keys = roomIds.stream()
                .map(id -> "room:" + id + ":seq")
                .toList();
        List<String> maxSeqs = redisTemplate.opsForValue().multiGet(keys);

        // Cassandra에서 유저의 모든 read position 조회
        List<ReadPosition> positions = readPositionRepository.findByUserId(userId);
        Map<Long, Long> lastSeqMap = new HashMap<>();
        for (ReadPosition pos : positions) {
            lastSeqMap.put(pos.getRoomId(), pos.getLastSeq());
        }

        // unread = maxSeq - lastSeq
        Map<Long, Long> result = new HashMap<>();
        for (int i = 0; i < roomIds.size(); i++) {
            long roomId = roomIds.get(i);
            long maxSeq = (maxSeqs != null && maxSeqs.get(i) != null)
                    ? Long.parseLong(maxSeqs.get(i)) : 0;
            long lastSeq = lastSeqMap.getOrDefault(roomId, 0L);
            long unread = Math.max(0, maxSeq - lastSeq);
            result.put(roomId, unread);
        }

        return result;
    }
}
