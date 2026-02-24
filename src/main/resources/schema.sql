CREATE TABLE IF NOT EXISTS users (
    nickname    VARCHAR(50)  NOT NULL PRIMARY KEY,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    token       VARCHAR(255) NOT NULL PRIMARY KEY,
    nickname    VARCHAR(50)  NOT NULL,
    expires_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS rooms (
    room_id     CHAR(36)     NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    created_by  VARCHAR(50)  NOT NULL,
    created_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS room_participants (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    room_id     CHAR(36)     NOT NULL,
    nickname    VARCHAR(50)  NOT NULL,
    joined_at   TIMESTAMP(6) NOT NULL,
    UNIQUE KEY uk_room_nickname (room_id, nickname),
    CONSTRAINT fk_participant_room FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);
