package com.racingadventure.exception;
/** Kegagalan menyimpan atau memuat sesi. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public class SaveGameException extends GameException { public SaveGameException(String message, Throwable cause) { super(message); initCause(cause); } }
