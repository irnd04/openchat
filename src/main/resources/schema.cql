CREATE KEYSPACE IF NOT EXISTS openchat
WITH replication = {
    'class': 'NetworkTopologyStrategy',
    'datacenter1': 3
};

USE openchat;

-- 채팅방 목록 (버킷 기반 파티셔닝)
CREATE TABLE IF NOT EXISTS chat_rooms (
    bucket       INT,
    created_at   TIMESTAMP,
    room_id      UUID,
    room_name    TEXT,
    created_by   TEXT,
    PRIMARY KEY ((bucket), created_at, room_id)
) WITH CLUSTERING ORDER BY (created_at DESC, room_id ASC);

-- 채팅방 단건 조회 (비정규화)
CREATE TABLE IF NOT EXISTS rooms_by_id (
    room_id      UUID,
    room_name    TEXT,
    created_by   TEXT,
    created_at   TIMESTAMP,
    PRIMARY KEY ((room_id))
);

-- 채팅 메시지 (시간 버킷 파티셔닝)
CREATE TABLE IF NOT EXISTS messages_by_room (
    room_id      UUID,
    bucket       INT,
    message_id   TIMEUUID,
    sender       TEXT,
    content      TEXT,
    created_at   TIMESTAMP,
    PRIMARY KEY ((room_id, bucket), message_id)
) WITH CLUSTERING ORDER BY (message_id DESC);

-- 채팅방 참여자
CREATE TABLE IF NOT EXISTS room_participants (
    room_id      UUID,
    nickname     TEXT,
    joined_at    TIMESTAMP,
    PRIMARY KEY ((room_id), nickname)
);

-- 사용자
CREATE TABLE IF NOT EXISTS users (
    nickname     TEXT,
    password     TEXT,
    created_at   TIMESTAMP,
    PRIMARY KEY ((nickname))
);

-- 사용자별 참여 채팅방
CREATE TABLE IF NOT EXISTS user_rooms (
    nickname     TEXT,
    joined_at    TIMESTAMP,
    room_id      UUID,
    room_name    TEXT,
    PRIMARY KEY ((nickname), joined_at, room_id)
) WITH CLUSTERING ORDER BY (joined_at DESC, room_id ASC);
