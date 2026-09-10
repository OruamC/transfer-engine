package com.oruam.transferengine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DatabaseSchemaTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void duplicateAccountNumberDigitShouldFail() {
        UUID owner = UUID.randomUUID();
        jdbcTemplate.update(
            "INSERT INTO accounts (id, number, digit, owner_id, balance) VALUES (?, ?, ?, ?, ?)",
            UUID.randomUUID(), "12345", "0", owner, 0
        );
        assertThrows(Exception.class, () ->
            jdbcTemplate.update(
                "INSERT INTO accounts (id, number, digit, owner_id, balance) VALUES (?, ?, ?, ?, ?)",
                UUID.randomUUID(), "12345", "0", owner, 0
            )
        );
    }

    @Test
    void negativeBalanceShouldFail() {
        UUID owner = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        jdbcTemplate.update(
            "INSERT INTO accounts (id, number, digit, owner_id, balance) VALUES (?, ?, ?, ?, ?)",
            accountId, "99999", "1", owner, 0
        );
        assertThrows(Exception.class, () ->
            jdbcTemplate.update("UPDATE accounts SET balance = ? WHERE id = ?", -1, accountId)
        );
    }

    @Test
    void transferToNonExistentAccountShouldFail() {
        UUID owner = UUID.randomUUID();
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        jdbcTemplate.update(
            "INSERT INTO accounts (id, number, digit, owner_id, balance) VALUES (?, ?, ?, ?, ?)",
            fromId, "11111", "0", owner, 1000
        );
        assertThrows(Exception.class, () ->
            jdbcTemplate.update(
                "INSERT INTO transfers (id, from_account_id, to_account_id, amount) VALUES (?, ?, ?, ?)",
                UUID.randomUUID(), fromId, toId, 100
            )
        );
    }
}
