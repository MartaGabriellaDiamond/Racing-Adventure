package com.racingadventure.model;

/** Koin yang dapat dikumpulkan pemain. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class Coin extends GameObject implements Collidable {
    private static final long serialVersionUID = 1L;
    public Coin(int x, int y) { super(x, y); }
    @Override public void moveDown(int amount) { y += amount; }
    @Override public int collisionRadius() { return 42; }
    @Override public boolean collidesWith(int px, int py, int radius) {
        return Math.abs(x - px) < collisionRadius() + radius && y > py - 55 && y < py + 60;
    }
    public int getScoreValue() { return 50; }
}
