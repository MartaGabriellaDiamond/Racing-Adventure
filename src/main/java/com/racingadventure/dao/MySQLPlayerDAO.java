package com.racingadventure.dao;
import com.racingadventure.model.PlayerProfile;
import java.sql.*;
import java.util.Optional;
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class MySQLPlayerDAO implements PlayerDAO {
    @Override public int saveOrFind(PlayerProfile player) throws SQLException {
        Optional<PlayerProfile> existing = findByName(player.getPlayerName());
        if (existing.isPresent()) return existing.get().getId();
        String sql = "INSERT INTO players(player_name) VALUES (?)";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, player.getPlayerName()); ps.executeUpdate();
            try (ResultSet rs=ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("ID pemain tidak berhasil dibuat.");
    }
    @Override public Optional<PlayerProfile> findByName(String name) throws SQLException {
        String sql="SELECT id, player_name FROM players WHERE player_name = ?";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,name); try(ResultSet rs=ps.executeQuery()) {
                if(rs.next()) return Optional.of(new PlayerProfile(rs.getInt("id"),rs.getString("player_name")));
            }
        } return Optional.empty();
    }
}
