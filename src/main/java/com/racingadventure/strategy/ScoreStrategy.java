package com.racingadventure.strategy;

/**
 * Strategy memisahkan rumus skor dari controller sehingga rumus dapat diganti tanpa mengubah alur simpan.
 * Pola ini diperlukan saat permainan memakai aturan skor klasik atau mode tantangan dengan bonus level.
 * Kedua kemungkinan tersebut memiliki perhitungan berbeda tetapi menggunakan kontrak yang sama.
 */

public interface ScoreStrategy { int calculate(int baseScore, int coins, int levelReached); }
