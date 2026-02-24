package com.openchat.config;

import io.hypersistence.tsid.TSID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.Statement;

@Configuration
public class TsidConfig {

    @Bean
    TSID.Factory tsidFactory(JdbcTemplate jdbc) {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS server_nodes (
                    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    created_at TIMESTAMP(6) NOT NULL
                )""");

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement(
                    "INSERT INTO server_nodes (created_at) VALUES (NOW(6))",
                    Statement.RETURN_GENERATED_KEYS);
            return ps;
        }, keyHolder);

        int nodeId = (int) (keyHolder.getKey().longValue() % 256);
        return TSID.Factory.newInstance256(nodeId);
    }
}
