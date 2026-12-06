package com.racingadventure.model;

/** Item bonus dengan efek berdasarkan jenisnya. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class PowerUp extends GameObject implements Collidable {
    private static final long serialVersionUID = 1L;
    public int type;
    public PowerUp(int x, int y, int type) { super(x, y); this.type = type; }
    @Override public void moveDown(int amount) { y += amount; }
    @Override public int collisionRadius() { return 45; }
    @Override public boolean collidesWith(int px, int py, int radius) {
        return Math.abs(x - px) < collisionRadius() + radius && y > py - 55 && y < py + 60;
    }
}
