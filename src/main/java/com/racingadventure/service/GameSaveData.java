package com.racingadventure.service;
import java.io.Serializable;
/** Snapshot progres yang dapat disimpan dan dilanjutkan. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public record GameSaveData(int level, int score, int coins, int nitro, int lives, int carChoice)
        implements Serializable {
    private static final long serialVersionUID = 1L;
    public GameSaveData {
        if(level<1 || level>5 || score<0 || coins<0 || nitro<0 || nitro>100 || lives<0 || carChoice<0 || carChoice>4)
            throw new IllegalArgumentException("Data simpanan permainan tidak valid.");
    }
}
