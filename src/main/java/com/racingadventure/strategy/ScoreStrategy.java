package com.racingadventure.strategy;

/**
 * Strategy memisahkan rumus skor dari controller sehingga rumus dapat diganti tanpa mengubah alur simpan.
 * Pola ini diperlukan saat permainan memakai aturan skor klasik atau mode tantangan dengan bonus level.
 * Kedua kemungkinan tersebut memiliki perhitungan berbeda tetapi menggunakan kontrak yang sama.
 */
// Atribusi AI: dibantu AI untuk menyusun kontrak strategi perhitungan skor proyek PBO II.
public interface ScoreStrategy { int calculate(int baseScore, int coins, int levelReached); }
