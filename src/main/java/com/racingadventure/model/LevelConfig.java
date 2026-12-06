package com.racingadventure.model;

import java.io.Serializable;

/** Konfigurasi misi untuk satu level. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public record LevelConfig(int number, String name, int coinGoal, int avoidGoal, int timeLimit)
        implements Serializable {
    public LevelConfig {
        if (number < 1 || number > 5 || coinGoal < 1 || timeLimit < 1)
            throw new IllegalArgumentException("Konfigurasi level tidak valid.");
    }
}
