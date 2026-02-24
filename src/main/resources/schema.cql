CREATE KEYSPACE IF NOT EXISTS openchat
WITH replication = {
    'class': 'NetworkTopologyStrategy',
    'datacenter1': 3
};

USE openchat;

-- 채팅 메시지 (시간 버킷 파티셔닝)
CREATE TABLE IF NOT EXISTS messages_by_room (
    room_id      BIGINT,
    bucket       INT,
    message_id   TIMEUUID,
    sender       TEXT,
    content      TEXT,
    created_at   TIMESTAMP,
    seq          BIGINT,
    PRIMARY KEY ((room_id, bucket), message_id)
) WITH CLUSTERING ORDER BY (message_id DESC)
  AND compaction = {
    'class': 'TimeWindowCompactionStrategy',
    'compaction_window_unit': 'DAYS',
    'compaction_window_size': 1
  };

-- 유저별 마지막 읽은 seq (안 읽은 메시지 계산용)
CREATE TABLE IF NOT EXISTS read_positions (
    user_id      BIGINT,
    room_id      BIGINT,
    last_seq     BIGINT,
    updated_at   TIMESTAMP,
    PRIMARY KEY (user_id, room_id)
);

-- 방별 읽은 위치 (메시지별 읽음 수 계산용)
CREATE TABLE IF NOT EXISTS read_positions_by_room (
    room_id      BIGINT,
    user_id      BIGINT,
    last_seq     BIGINT,
    updated_at   TIMESTAMP,
    PRIMARY KEY (room_id, user_id)
);
