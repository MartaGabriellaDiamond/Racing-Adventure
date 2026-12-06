package com.racingadventure.model;

import java.io.Serializable;

/** Induk seluruh objek yang bergerak pada lintasan. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public abstract class GameObject implements Serializable {
    private static final long serialVersionUID = 1L;
    public int x;
    public int y;
    protected GameObject(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public abstract void moveDown(int amount);
    public abstract int collisionRadius();
}
