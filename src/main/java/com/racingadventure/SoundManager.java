package com.racingadventure;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class SoundManager {
    private static Clip music;
    private static String currentTrack = "";
    private static final ConcurrentHashMap<String, Set<Clip>> activeEffects = new ConcurrentHashMap<>();
    private SoundManager() {}

    public static void startMenuMusic() { playMusic("menu-loop", 0.0f); }
    public static void startRaceMusic() { playMusic("racing-loop", 6.0f); }

    public static void startGameOverMusicAfterCrash() {
        javax.swing.Timer delay = new javax.swing.Timer(500, e -> playMusic("game-over", 3.0f));
        delay.setRepeats(false);
        delay.start();
    }

    private static void playMusic(String track, float gainDb) {
        try {
            if (music != null && music.isRunning() && track.equals(currentTrack)) return;
            stopMusic();
            var in = SoundManager.class.getResourceAsStream("/audio/" + track + ".wav");
            if (in == null) return;
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
            music = AudioSystem.getClip();
            music.open(audio);
            setVolume(music, gainDb);
            currentTrack = track;
            music.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception ex) {
            System.err.println("Audio musik tidak dapat diputar: " + track + " - " + ex.getMessage());
        }
    }

    public static void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
        currentTrack = "";
    }

    /** Menghentikan efek tertentu yang masih berjalan, misalnya tepuk tangan saat pindah level. */
    public static void stopEffect(String name) {
        Set<Clip> clips = activeEffects.remove(name);
        if (clips == null) return;
        for (Clip clip : clips) {
            try { clip.stop(); } catch (Exception ignored) {}
            try { clip.close(); } catch (Exception ignored) {}
        }
    }

    public static void effect(String name) {
        try {
            var in = SoundManager.class.getResourceAsStream("/audio/" + name + ".wav");
            if (in == null) return;
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            float effectGain;
            if ("coin".equals(name)) effectGain = -8.0f;
            else if ("applause".equals(name)) effectGain = -2.5f;
            else if ("finish-fanfare".equals(name)) effectGain = 2.0f;
            else if ("crash".equals(name)) effectGain = 4.0f;
            else effectGain = -1.0f;
            setVolume(clip, effectGain);

            Set<Clip> clips = activeEffects.computeIfAbsent(name, key -> ConcurrentHashMap.newKeySet());
            clips.add(clip);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clips.remove(clip);
                    if (clips.isEmpty()) activeEffects.remove(name, clips);
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception ex) {
            System.err.println("Efek audio tidak dapat diputar: " + name + " - " + ex.getMessage());
        }
    }

    private static void setVolume(Clip clip, float gainDb) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb)));
        }
    }
}
