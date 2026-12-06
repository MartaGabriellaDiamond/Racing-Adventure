package com.racingadventure.model;

import java.util.Random;

/** Rintangan kendaraan/boss pada lintasan. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class Obstacle extends GameObject implements Collidable {
    private static final long serialVersionUID = 1L;
    public int type;
    public boolean moving;
    public int phase;
    public Obstacle(int x, int y, int type, boolean moving) {
        super(x, y); this.type = type; this.moving = moving; this.phase = new Random().nextInt(100);
    }
    @Override public void moveDown(int amount) { y += amount; }
    @Override public int collisionRadius() { return 58; }
    @Override public boolean collidesWith(int px, int py, int radius) {
        return Math.abs(x - px) < collisionRadius() + radius && y > py - 75 && y < py + 60;
    }
}
