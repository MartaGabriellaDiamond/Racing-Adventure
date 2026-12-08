package com.racingadventure.controller;

import com.racingadventure.dao.*;
import com.racingadventure.model.*;
import com.racingadventure.exception.InvalidPlayerException;
import com.racingadventure.strategy.ScoreStrategy;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Penghubung aturan aplikasi dengan lapisan DAO.
 * Mengatur penyimpanan hasil permainan dan pengambilan leaderboard.
 *
 * @author Marta Gabriella
 */

public class GameController {

    private final PlayerDAO playerDAO;
    private final ScoreDAO scoreDAO;
    private final ScoreStrategy scoreStrategy;

    /**
     * Membuat controller dengan DAO pemain, DAO skor, dan strategi perhitungan skor.
     *
     * @param playerDAO objek untuk mengelola data pemain
     * @param scoreDAO objek untuk mengelola data skor
     * @param scoreStrategy strategi untuk menghitung skor akhir
     */
    public GameController(PlayerDAO playerDAO, ScoreDAO scoreDAO, ScoreStrategy scoreStrategy) {
        this.playerDAO = playerDAO;
        this.scoreDAO = scoreDAO;
        this.scoreStrategy = scoreStrategy;
    }
    
    public int registerPlayer(String playerName) throws SQLException, InvalidPlayerException {
    if (playerName == null || playerName.isBlank()) {
        throw new InvalidPlayerException("Nama pemain wajib diisi.");
    }

    PlayerProfile profile = new PlayerProfile(0, playerName.trim());

    return playerDAO.saveOrFind(profile);
}

    /**
     * Menyimpan hasil permainan ke database.
     *
     * @param playerName nama pemain
     * @param score skor dasar permainan
     * @param coins jumlah koin yang diperoleh
     * @param level level terakhir yang dicapai
     * @throws SQLException jika terjadi kesalahan database
     * @throws InvalidPlayerException jika nama pemain tidak valid
     */
    public void recordResult(String playerName, int score, int coins, int level)
            throws SQLException, InvalidPlayerException {

        if (playerName == null || playerName.isBlank()) {
            throw new InvalidPlayerException(
                    "Nama pemain wajib diisi sebelum skor disimpan.");
        }

        PlayerProfile profile = new PlayerProfile(0, playerName);
        int id = playerDAO.saveOrFind(profile);
        int finalScore = scoreStrategy.calculate(score, coins, level);

        scoreDAO.insert(new ScoreRecord(
                id, finalScore, coins, level, LocalDateTime.now()));
    }

    /**
     * Mengambil daftar pemain dengan skor tertinggi.
     *
     * @param limit jumlah maksimal data leaderboard
     * @return daftar data leaderboard berdasarkan skor tertinggi
     * @throws SQLException jika terjadi kesalahan saat mengambil data
     */
    public List<LeaderboardEntry> getTopLeaderboard(int limit) throws SQLException {
        return scoreDAO.topLeaderboard(limit);
    }
}
