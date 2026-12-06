package com.racingadventure.model;

import java.io.Serializable;

/** Profil pemain yang disimpan pada basis data. */

public class PlayerProfile implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private final String playerName;
    public PlayerProfile(int id, String playerName) {
        if (playerName == null || playerName.isBlank()) throw new IllegalArgumentException("Nama pemain tidak boleh kosong.");
        this.id = id; this.playerName = playerName;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPlayerName() { return playerName; }
}
