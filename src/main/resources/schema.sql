CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL PRIMARY KEY,
    nickname    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id          BIGINT       NOT NULL PRIMARY KEY,
    token       VARCHAR(255) NOT NULL UNIQUE,
    user_id     BIGINT       NOT NULL,
    expires_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS rooms (
    id            BIGINT       NOT NULL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    created_by_id BIGINT       NOT NULL,
    created_by    VARCHAR(50)  NOT NULL,
    created_at    TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS room_participants (
    id          BIGINT       NOT NULL PRIMARY KEY,
    room_id     BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    nickname    VARCHAR(50)  NOT NULL,
    joined_at   TIMESTAMP(6) NOT NULL,
    UNIQUE KEY uk_room_user (room_id, user_id),
    CONSTRAINT fk_participant_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);
