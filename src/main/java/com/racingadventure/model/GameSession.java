
package com.racingadventure.model;

import java.util.*;
import com.racingadventure.exception.InvalidLevelException;

/**
 * Mengelola data sesi permainan, konfigurasi level,
 * pemain, dan koleksi objek permainan.
 *
 * @author Marta Gabriella
 */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class GameSession {

    private final Player player;
    private final Map<Integer, LevelConfig> levels = new LinkedHashMap<>();
    private final List<GameObject> objects = new ArrayList<>();

    /**
     * Membuat sesi permainan dan menginisialisasi lima level.
     *
     * @param player pemain yang mengikuti sesi permainan
     */
    public GameSession(Player player) {
        this.player = Objects.requireNonNull(player);

        String[] names = {
            "MISI PEMANASAN", "JALAN LICIN", "BALAPAN HUJAN",
            "KEJAR-KEJARAN", "FINAL CHALLENGE"
        };

        int[] coins = {10, 15, 20, 25, 30};
        int[] avoids = {5, 8, 0, 12, 0};
        int[] times = {60, 65, 50, 60, 75};

        for (int i = 0; i < 5; i++) {
            levels.put(i + 1,
                    new LevelConfig(i + 1, names[i], coins[i], avoids[i], times[i]));
        }
    }

    /**
     * Mengambil data pemain dalam sesi permainan.
     *
     * @return objek pemain
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Mengambil seluruh konfigurasi level yang tersedia.
     *
     * @return peta konfigurasi level yang tidak dapat dimodifikasi
     */
    public Map<Integer, LevelConfig> getLevels() {
        return Collections.unmodifiableMap(levels);
    }

    /**
     * Mengambil konfigurasi berdasarkan nomor level.
     *
     * @param number nomor level yang ingin dicari
     * @return konfigurasi level atau null jika tidak ditemukan
     */
    public LevelConfig getLevel(int number) {
        return levels.get(number);
    }

    /**
     * Mengambil konfigurasi level dan memvalidasi nomor level.
     *
     * @param number nomor level yang ingin diperiksa
     * @return konfigurasi level yang sesuai
     * @throws InvalidLevelException jika nomor level tidak berada pada rentang 1 sampai 5
     */
    public LevelConfig requireLevel(int number) throws InvalidLevelException {
        LevelConfig config = levels.get(number);

        if (config == null) {
            throw new InvalidLevelException(
                    "Level harus berada pada rentang 1 sampai 5.");
        }

        return config;
    }

    /**
     * Mengambil daftar objek permainan dalam sesi.
     *
     * @return daftar objek permainan
     */
    public List<GameObject> getObjects() {
        return objects;
    }

    /**
     * Menggerakkan seluruh objek permainan ke bawah.
     *
     * @param amount jarak pergerakan objek
     */
    public void moveObjects(int amount) {
        for (GameObject object : objects) {
            object.moveDown(amount);
        }
    }

    /**
     * Mengurutkan objek permainan berdasarkan posisi Y.
     *
     * @return daftar objek baru yang sudah diurutkan berdasarkan posisi Y
     */
    public List<GameObject> sortedObjectsByY() {
        List<GameObject> result = new ArrayList<>(objects);
        result.sort(Comparator.comparingInt(GameObject::getY));
        return result;
    }
}
