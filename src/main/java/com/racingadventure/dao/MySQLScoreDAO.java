package com.racingadventure.dao;

import com.racingadventure.model.ScoreRecord;
import com.racingadventure.model.LeaderboardEntry;
import java.sql.*;
import java.util.*;

public class MySQLScoreDAO implements ScoreDAO {

    @Override
    public void insert(ScoreRecord score) throws SQLException {
        String sql = "INSERT INTO scores(player_id, score, coins, level_reached, played_at) VALUES (?,?,?,?,?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, score.playerId());
            ps.setInt(2, score.score());
            ps.setInt(3, score.coins());
            ps.setInt(4, score.levelReached());
            ps.setTimestamp(5, Timestamp.valueOf(score.playedAt()));
            ps.executeUpdate();
        }
    }

    @Override
    public List<ScoreRecord> topScores(int limit) throws SQLException {
        if (limit < 1 || limit > 100) {
            throw new SQLException("Batas papan skor harus 1 sampai 100.");
        }

        List<ScoreRecord> rows = new ArrayList<>();

        String sql = "SELECT player_id, score, coins, level_reached, played_at "
                   + "FROM scores ORDER BY score DESC LIMIT ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ScoreRecord(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getInt(3),
                        rs.getInt(4),
                        rs.getTimestamp(5).toLocalDateTime()
                    ));
                }
            }
        }

        return rows;
    }

    @Override
    public List<LeaderboardEntry> topLeaderboard(int limit) throws SQLException {
        if (limit < 1 || limit > 100) {
            throw new SQLException("Batas papan skor harus 1 sampai 100.");
        }

        List<LeaderboardEntry> rows = new ArrayList<>();

        String sql = """
            SELECT p.player_name, s.score, s.coins,
                   s.level_reached, s.played_at
            FROM scores s
            JOIN players p ON s.player_id = p.id
            ORDER BY s.score DESC, s.played_at ASC
            LIMIT ?
            """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new LeaderboardEntry(
                        rs.getString("player_name"),
                        rs.getInt("score"),
                        rs.getInt("coins"),
                        rs.getInt("level_reached"),
                        rs.getTimestamp("played_at").toLocalDateTime()
                    ));
                }
            }
        }

        return rows;
    }
}
