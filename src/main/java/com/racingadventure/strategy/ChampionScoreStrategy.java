package com.racingadventure.strategy;
/** Skor tantangan: bonus penyelesaian level ditambahkan pada skor klasik. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class ChampionScoreStrategy implements ScoreStrategy {
    @Override public int calculate(int baseScore, int coins, int levelReached) { return baseScore + coins * 10 + levelReached * 100; }
}
