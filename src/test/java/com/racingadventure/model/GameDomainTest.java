package com.racingadventure.model;

import com.racingadventure.exception.InvalidLevelException;
import com.racingadventure.service.GameSaveData;
import com.racingadventure.service.GameSaveService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class GameDomainTest {
    @TempDir Path tempDir;

    @Test void obstacleBergerakTurun() {
        Obstacle obstacle = new Obstacle(340, 10, 0, false);
        obstacle.moveDown(25);
        assertEquals(35, obstacle.getY());
    }

    @Test void coinMenghasilkanLimaPuluhPoin() {
        Coin coin = new Coin(340, 20);
        assertEquals(50, coin.getScoreValue());
    }

    @Test void tabrakanTepatPadaBatasKoinTerdeteksi() {
        Coin coin = new Coin(340, 565);
        assertTrue(coin.collidesWith(340, 565, 0));
    }

    @Test void levelPertamaMemilikiBatasWaktuEnamPuluhDetik() {
        GameSession session = new GameSession(new Player("Tester", 0));
        assertEquals(60, session.getLevel(1).timeLimit());
    }

    @Test void levelDiLuarRentangMenghasilkanEksepsi() {
        GameSession session = new GameSession(new Player("Tester", 0));
        assertThrows(InvalidLevelException.class, () -> session.requireLevel(6));
    }

    @Test void dataSimpanDapatDimuatKembali() throws Exception {
        GameSaveService service = new GameSaveService(tempDir.resolve("save.dat"));
        GameSaveData expected = new GameSaveData(3, 1250, 20, 80, 2, 4);
        service.save(expected);
        assertEquals(expected, service.load());
    }

    @Test void dataSimpanMenolakNilaiLevelTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> new GameSaveData(7, 0, 0, 100, 3, 0));
    }
}
