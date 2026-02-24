package com.openchat.service;

import com.openchat.model.ReadPosition;
import com.openchat.model.ReadPositionByRoom;
import com.openchat.repository.cassandra.ReadPositionByRoomRepository;
import com.openchat.repository.cassandra.ReadPositionRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class ReadPositionService {

    private final ReadPositionRepository readPositionRepository;
    private final ReadPositionByRoomRepository readPositionByRoomRepository;
    private final StringRedisTemplate redisTemplate;

    public ReadPositionService(ReadPositionRepository readPositionRepository,
                               ReadPositionByRoomRepository readPositionByRoomRepository,
                               StringRedisTemplate redisTemplate) {
        this.readPositionRepository = readPositionRepository;
        this.readPositionByRoomRepository = readPositionByRoomRepository;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 읽음 처리: 양쪽 테이블에 동시 저장
     * @return 저장된 maxSeq (STOMP broadcast용)
     */
    public long markAsRead(long userId, long roomId) {
        String maxSeqStr = redisTemplate.opsForValue().get("room:" + roomId + ":seq");
        long maxSeq = maxSeqStr != null ? Long.parseLong(maxSeqStr) : 0;

        Instant now = Instant.now();
        readPositionRepository.save(new ReadPosition(userId, roomId, maxSeq, now));
        readPositionByRoomRepository.save(new ReadPositionByRoom(roomId, userId, maxSeq, now));

        return maxSeq;
    }

    public void deleteForRoom(long roomId, List<Long> userIds) {
        for (long userId : userIds) {
            readPositionRepository.deleteByUserIdAndRoomId(userId, roomId);
        }
        readPositionByRoomRepository.deleteByRoomId(roomId);
        redisTemplate.delete("room:" + roomId + ":seq");
    }

    /**
     * 메시지별 안 읽은 수 계산.
     * 방의 read_positions_by_room에서 각 유저의 lastSeq를 조회 → 정렬 → 이진탐색
     * unreadCount = participantCount - count(lastSeq >= msg.seq)
     */
    public Map<Long, Integer> getMessageUnreadCounts(long roomId, int participantCount, List<Long> seqs) {
        if (seqs.isEmpty()) {
            return Collections.emptyMap();
        }

        List<ReadPositionByRoom> positions = readPositionByRoomRepository.findByRoomId(roomId);
        long[] sortedLastSeqs = positions.stream()
                .mapToLong(ReadPositionByRoom::getLastSeq)
                .sorted()
                .toArray();

        Map<Long, Integer> result = new HashMap<>();
        for (long seq : seqs) {
            // sortedLastSeqs에서 seq 이상인 값의 개수 = 읽은 사람 수
            int readCount = countGreaterOrEqual(sortedLastSeqs, seq);
            int unread = Math.max(0, participantCount - readCount);
            result.put(seq, unread);
        }
        return result;
    }

    /**
     * 정렬된 배열에서 target 이상인 원소 수 (이진탐색)
     */
    private int countGreaterOrEqual(long[] sorted, long target) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (sorted[mid] < target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return sorted.length - lo;
    }

    public Map<Long, Long> getUnreadCounts(long userId, List<Long> roomIds) {
        if (roomIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<String> keys = roomIds.stream()
                .map(id -> "room:" + id + ":seq")
                .toList();
        List<String> maxSeqs = redisTemplate.opsForValue().multiGet(keys);

        List<ReadPosition> positions = readPositionRepository.findByUserId(userId);
        Map<Long, Long> lastSeqMap = new HashMap<>();
        for (ReadPosition pos : positions) {
            lastSeqMap.put(pos.getRoomId(), pos.getLastSeq());
        }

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
