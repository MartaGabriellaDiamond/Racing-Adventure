
package com.racingadventure.service;

import com.racingadventure.exception.SaveGameException;
import java.io.*;
import java.nio.file.*;

/**
 * Menangani penyimpanan dan pemuatan progres permainan
 * menggunakan mekanisme serialisasi Java.
 *
 * @author Marta Gabriella
 */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class GameSaveService {

    private final Path savePath;

    /**
     * Membuat layanan penyimpanan dengan lokasi file bawaan.
     * Lokasi penyimpanan adalah data/racing-save.dat.
     */
    public GameSaveService() {
        this(Path.of("data", "racing-save.dat"));
    }

    /**
     * Membuat layanan penyimpanan dengan lokasi file tertentu.
     *
     * @param savePath lokasi file untuk menyimpan progres permainan
     */
    public GameSaveService(Path savePath) {
        this.savePath = savePath;
    }

    /**
     * Menyimpan data progres permainan ke dalam file.
     *
     * @param data data permainan yang akan disimpan
     * @throws SaveGameException jika proses penyimpanan gagal
     */
    public void save(GameSaveData data) throws SaveGameException {
        try {
            Path parent = savePath.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectOutputStream out =
                    new ObjectOutputStream(Files.newOutputStream(savePath))) {
                out.writeObject(data);
            }

        } catch (IOException ex) {
            throw new SaveGameException(
                    "Progres permainan gagal disimpan.", ex);
        }
    }

    /**
     * Membaca dan memuat data progres permainan dari file.
     *
     * @return data progres permainan yang berhasil dibaca
     * @throws SaveGameException jika file tidak ditemukan atau gagal dibaca
     */
    public GameSaveData load() throws SaveGameException {
        try (ObjectInputStream in =
                new ObjectInputStream(Files.newInputStream(savePath))) {

            Object value = in.readObject();

            if (value instanceof GameSaveData data) {
                return data;
            }

            throw new IOException("Format berkas simpanan tidak dikenal.");

        } catch (IOException | ClassNotFoundException ex) {
            throw new SaveGameException(
                    "Simpanan tidak ditemukan atau tidak dapat dibaca.", ex);
        }
    }

    /**
     * Memeriksa apakah file penyimpanan tersedia.
     *
     * @return true jika file penyimpanan tersedia, selain itu false
     */
    public boolean exists() {
        return Files.isRegularFile(savePath);
    }
}
