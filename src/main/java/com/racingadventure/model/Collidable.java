package com.racingadventure.model;

/** Kontrak objek permainan yang dapat diperiksa tabrakannya. */

public interface Collidable {
    boolean collidesWith(int x, int y, int radius);
}
