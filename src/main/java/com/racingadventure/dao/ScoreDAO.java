package com.racingadventure.dao;

import com.racingadventure.model.ScoreRecord;
import com.racingadventure.model.LeaderboardEntry;
import java.sql.SQLException;
import java.util.List;

// Atribusi AI: dibantu AI untuk menambahkan fungsi pengambilan data leaderboard.
public interface ScoreDAO {

    void insert(ScoreRecord score) throws SQLException;

    List<ScoreRecord> topScores(int limit) throws SQLException;

    List<LeaderboardEntry> topLeaderboard(int limit) throws SQLException;
}

