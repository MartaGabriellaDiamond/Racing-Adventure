package com.racingadventure.dao;
import com.racingadventure.model.PlayerProfile;
import java.sql.SQLException;
import java.util.Optional;
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public interface PlayerDAO {
    int saveOrFind(PlayerProfile player) throws SQLException;
    Optional<PlayerProfile> findByName(String name) throws SQLException;
}
