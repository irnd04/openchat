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
    PRIMARY KEY ((room_id, bucket), message_id)
) WITH CLUSTERING ORDER BY (message_id DESC)
  AND compaction = {
    'class': 'TimeWindowCompactionStrategy',
    'compaction_window_unit': 'DAYS',
    'compaction_window_size': 1
  };
