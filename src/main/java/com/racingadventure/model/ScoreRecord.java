package com.racingadventure.model;

import java.time.LocalDateTime;

/** Catatan hasil permainan untuk papan skor. */

public record ScoreRecord(int playerId, int score, int coins, int levelReached, LocalDateTime playedAt) {
    public ScoreRecord {
        if (playerId < 1 || score < 0 || coins < 0 || levelReached < 1 || levelReached > 5 || playedAt == null)
            throw new IllegalArgumentException("Data skor tidak valid.");
    }
}
