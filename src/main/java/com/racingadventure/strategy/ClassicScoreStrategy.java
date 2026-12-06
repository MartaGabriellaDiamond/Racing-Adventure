package com.racingadventure.strategy;
/** Skor klasik: skor permainan ditambah bonus koin. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class ClassicScoreStrategy implements ScoreStrategy {
    @Override public int calculate(int baseScore, int coins, int levelReached) { return baseScore + coins * 10; }
}
