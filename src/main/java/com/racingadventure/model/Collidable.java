package com.racingadventure.model;

/** Kontrak objek permainan yang dapat diperiksa tabrakannya. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public interface Collidable {
    boolean collidesWith(int x, int y, int radius);
}
