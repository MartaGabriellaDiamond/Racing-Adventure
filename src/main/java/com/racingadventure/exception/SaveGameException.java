package com.racingadventure.exception;
/** Kegagalan menyimpan atau memuat sesi. */

public class SaveGameException extends GameException { public SaveGameException(String message, Throwable cause) { super(message); initCause(cause); } }
