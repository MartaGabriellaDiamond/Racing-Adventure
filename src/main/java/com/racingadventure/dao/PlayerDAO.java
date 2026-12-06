package com.racingadventure.dao;
import com.racingadventure.model.PlayerProfile;
import java.sql.SQLException;
import java.util.Optional;

public interface PlayerDAO {
    int saveOrFind(PlayerProfile player) throws SQLException;
    Optional<PlayerProfile> findByName(String name) throws SQLException;
}
