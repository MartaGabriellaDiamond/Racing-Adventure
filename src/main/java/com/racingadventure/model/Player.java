package com.racingadventure.model;

import java.io.Serializable;

/** Data pemain aktif dan pilihan mobilnya. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String name;
    private int carColor;
    public Player(String name, int carColor) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama pemain wajib diisi.");
        this.name = name; this.carColor = carColor;
    }
    public String getName() { return name; }
    public int getCarColor() { return carColor; }
    public void setCarColor(int carColor) { this.carColor = carColor; }
}
