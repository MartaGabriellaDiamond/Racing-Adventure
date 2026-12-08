package com.racingadventure.view;

import com.racingadventure.SoundManager;
import com.racingadventure.model.*;
import com.racingadventure.service.*;
import com.racingadventure.exception.SaveGameException;
import com.racingadventure.dao.*;
import com.racingadventure.controller.GameController;
import com.racingadventure.strategy.ClassicScoreStrategy;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.concurrent.*;

public class GamePanel extends JPanel implements KeyListener, AutoCloseable {

    private enum Screen {
        MENU, GARAGE, LEADERBOARD, PLAYING, PAUSED,
        LEVEL_COMPLETE, FINISH, GAME_OVER
    }

    private Screen screen = Screen.MENU;

    private final ScheduledExecutorService gameLoop =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "racing-game-loop");
                t.setDaemon(true);
                return t;
            });

    private final GameSaveService saveService = new GameSaveService();

    private final GameSession session = new GameSession(
            new Player(System.getProperty("racing.player", "Pemain"), 0)
    );

    private final GameController controller = new GameController(
            new MySQLPlayerDAO(),
            new MySQLScoreDAO(),
            new ClassicScoreStrategy()
    );

    private boolean resultRecorded = false;

    // Data leaderboard
    private java.util.List<LeaderboardEntry> leaderboardEntries =
            new ArrayList<>();

    private boolean leaderboardLoading = false;
    private String leaderboardMessage = "Memuat leaderboard...";

    private final Random random = new Random();
    private final boolean[] keys = new boolean[256];

    private final int[] carColors = {
        0xF04452, 0x22A7F0, 0xF4B942, 0x9B6BDB, 0x20B887
    };

    private int carChoice = 0, playerX = 480, score = 0,
            coins = 0, level = 1, nitro = 100, lives = 3, crashes = 0;

    private final String[] levelNames = {
        "MISI PEMANASAN", "JALAN LICIN", "BALAPAN HUJAN",
        "KEJAR-KEJARAN", "FINAL CHALLENGE"
    };

    private final int[] coinGoals = {10, 15, 20, 25, 30};
    private final int[] avoidGoals = {5, 8, 0, 12, 0};
    private final int[] timeLimits = {60, 65, 50, 60, 75};

    private int roadOffset = 0, spawnTick = 0, invincible = 0,
            avoided = 0, levelCoins = 0, secondsLeft = 60;

    private int shield = 0, nitroBoost = 0, slide = 0,
            rainTick = 0, bossHealth = 3, celebration = 0;

    private double distance = 0, speed = 5.0, elapsed = 0;

    private final java.util.List<Obstacle> obstacles = new ArrayList<>();
    private final java.util.List<Coin> pickups = new ArrayList<>();
    private final java.util.List<PowerUp> powerUps = new ArrayList<>();

    private long lastFrame = System.nanoTime();

    /** Membuat panel permainan, memasang input, dan memulai game loop. */
    public GamePanel() {
        setPreferredSize(new Dimension(960, 680));
        setFocusable(true);
        addKeyListener(this);

        gameLoop.scheduleAtFixedRate(
                this::gameTick, 0, 16, TimeUnit.MILLISECONDS
        );

        SoundManager.startMenuMusic();
    }

    private synchronized void gameTick() {
        long now = System.nanoTime();
        double dt = Math.min(.04, (now - lastFrame) / 1_000_000_000.0);
        lastFrame = now;

        if (screen == Screen.PLAYING) {
            updateGame(dt);
        }

        if (celebration > 0) {
            celebration--;
        }

        SwingUtilities.invokeLater(this::repaint);
    }

    /** Menghentikan game loop dan musik ketika jendela ditutup. */
    @Override
    public void close() {
        gameLoop.shutdownNow();
        SoundManager.stopMusic();
    }

    private void newGame() {
    String nama;

    while (true) {
        nama = JOptionPane.showInputDialog(
            this,
            "Masukkan nama pemain:",
            "RACING ADVENTURE",
            JOptionPane.QUESTION_MESSAGE
        );

        if (nama == null) {
            return;
        }

        nama = nama.trim();

        if (!nama.isEmpty()) {
            break;
        }

        JOptionPane.showMessageDialog(
            this,
            "Nama pemain tidak boleh kosong!",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
    }

    try {
        // Simpan atau cari pemain di database
        controller.registerPlayer(nama);

        // Atur pemain aktif
        session.setPlayer(new Player(nama, 0));

        // Reset permainan
        level = 1;
        score = 0;
        coins = 0;
        nitro = 100;
        lives = 3;
        crashes = 0;
        resultRecorded = false;

        startLevel();

    } catch (java.sql.SQLException |
             com.racingadventure.exception.InvalidPlayerException ex) {

        JOptionPane.showMessageDialog(
            this,
            "Gagal menyimpan pemain ke database: " + ex.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

    /** Mengatur ulang kondisi lintasan untuk level aktif. */
    private void startLevel() {
        try {
            session.requireLevel(level);
        } catch (com.racingadventure.exception.InvalidLevelException ex) {
            screen = Screen.GAME_OVER;
            return;
        }

        distance = 0;
        speed = 5 + (level - 1) * .65;
        playerX = 480;

        obstacles.clear();
        pickups.clear();
        powerUps.clear();
        session.getObjects().clear();

        spawnTick = 0;
        invincible = 0;
        avoided = 0;
        levelCoins = 0;
        elapsed = 0;
        secondsLeft = session.getLevel(level).timeLimit();

        shield = 0;
        nitroBoost = 0;
        slide = 0;
        bossHealth = 3;

        screen = Screen.PLAYING;

        SoundManager.startRaceMusic();
        requestFocusInWindow();
    }

    /** Memperbarui aturan permainan berdasarkan waktu antar-frame. */
    private void updateGame(double dt) {
        elapsed += dt;
        secondsLeft = Math.max(
                0,
                session.getLevel(level).timeLimit() - (int) elapsed
        );

        if (secondsLeft <= 0) {
            screen = Screen.GAME_OVER;
            SoundManager.startGameOverMusicAfterCrash();
            recordResult();
            return;
        }

        boolean boosting =
                (keys[KeyEvent.VK_SPACE] || keys[KeyEvent.VK_SHIFT])
                && nitro > 0;

        if (boosting) {
            nitro = Math.max(0, nitro - 1);
            nitroBoost = Math.max(nitroBoost, 12);
        } else if (((int) (elapsed * 10)) % 4 == 0) {
            nitro = Math.min(100, nitro + 1);
        }

        if (nitroBoost > 0) {
            nitroBoost--;
        }

        speed = Math.min(
                level == 5 ? 13 : 11,
                5 + (level - 1) * .65
                + (boosting ? 2.8 : 0)
                + (level == 4 ? elapsed * .025 : 0)
        );

        int move = (int) (430 * dt);

        if (slide > 0) {
            slide--;

            if (keys[KeyEvent.VK_LEFT] || keys[KeyEvent.VK_A]) {
                playerX -= move / 2 + 2;
            } else if (keys[KeyEvent.VK_RIGHT] || keys[KeyEvent.VK_D]) {
                playerX += move / 2 + 2;
            } else {
                playerX += (playerX < 480 ? 1 : -1) * Math.min(3, move);
            }
        } else {
            if (keys[KeyEvent.VK_LEFT] || keys[KeyEvent.VK_A]) {
                playerX -= move;
            }

            if (keys[KeyEvent.VK_RIGHT] || keys[KeyEvent.VK_D]) {
                playerX += move;
            }
        }

        playerX = Math.max(285, Math.min(675, playerX));

        roadOffset = (roadOffset + (int) (speed * dt * 75)) % 90;
        distance += speed * dt * 8;
        rainTick++;

        if (invincible > 0) {
            invincible--;
        }

        spawnTick++;

        int spawnRate = Math.max(14, 48 - level * 7);

        if (spawnTick > spawnRate) {
            spawnTick = 0;

            int lane = random.nextInt(3);
            int x = 340 + lane * 140;

            int type = level == 5 && random.nextDouble() < .25
                    ? 3
                    : (level == 4 && random.nextDouble() < .18
                    ? 2 : random.nextInt(2));

            Obstacle obstacle = new Obstacle(
                    x, -100, type,
                    level >= 5 || random.nextDouble() < .25
            );

            obstacles.add(obstacle);
            session.getObjects().add(obstacle);

            if (random.nextDouble() < (level >= 3 ? .95 : .88)) {
                Coin coin = new Coin(
                        340 + random.nextInt(3) * 140, -230
                );

                pickups.add(coin);
                session.getObjects().add(coin);
            }

            if (random.nextDouble() < .12) {
                PowerUp power = new PowerUp(
                        340 + random.nextInt(3) * 140,
                        -300,
                        random.nextInt(3)
                );

                powerUps.add(power);
                session.getObjects().add(power);
            }

            if (level == 2 && random.nextDouble() < .20) {
                PowerUp power = new PowerUp(
                        340 + random.nextInt(3) * 140, -400, 3
                );

                powerUps.add(power);
                session.getObjects().add(power);
            }
        }

        session.moveObjects((int) (speed * dt * 78));

        if (level == 5) {
            for (Obstacle obstacle : obstacles) {
                obstacle.moveDown((int) (speed * dt * 27));
            }
        }

        Iterator<Obstacle> oi = obstacles.iterator();

        while (oi.hasNext()) {
            Obstacle o = oi.next();

            if (o.moving) {
                o.x += (int) (Math.sin((o.y + o.phase) / 38.0) * 3.5);
            }

            if (o.y > 740) {
                oi.remove();
                session.getObjects().remove(o);
                avoided++;
                continue;
            }

            if (invincible == 0
                    && o.collidesWith(playerX, 565, 0)
                    && o.y > 490 && o.y < 625) {

                if (o.type == 3 && level == 5) {
                    bossHealth--;

                    if (bossHealth > 0) {
                        o.y = 455;
                        invincible = 65;
                        SoundManager.effect("crash");
                        continue;
                    }
                }

                if (shield > 0) {
                    shield = 0;
                    invincible = 75;
                    o.y = 800;
                    session.getObjects().remove(o);
                    SoundManager.effect("coin");
                    continue;
                }

                invincible = 85;
                crashes++;
                lives--;
                score = Math.max(0, score - 100);

                SoundManager.effect("crash");

                o.y = 800;
                session.getObjects().remove(o);
                nitro = Math.max(0, nitro - 20);

                if (lives <= 0) {
                    screen = Screen.GAME_OVER;
                    SoundManager.startGameOverMusicAfterCrash();
                    recordResult();
                    break;
                }
            }
        }

        Iterator<Coin> ci = pickups.iterator();

        while (ci.hasNext()) {
            Coin c = ci.next();

            if (c.y > 740) {
                ci.remove();
                session.getObjects().remove(c);
                continue;
            }

            if (c.collidesWith(playerX, 565, 0)
                    && c.y > 510 && c.y < 625) {

                coins++;
                levelCoins++;
                score += 50;
                nitro = Math.min(100, nitro + 8);

                SoundManager.effect("coin");

                ci.remove();
                session.getObjects().remove(c);
            }
        }

        Iterator<PowerUp> pi = powerUps.iterator();

        while (pi.hasNext()) {
            PowerUp p = pi.next();

            if (p.y > 740) {
                pi.remove();
                session.getObjects().remove(p);
                continue;
            }

            if (p.collidesWith(playerX, 565, 0)
                    && p.y > 510 && p.y < 625) {

                if (p.type == 0) {
                    nitro = 100;
                    nitroBoost = 150;
                } else if (p.type == 1) {
                    shield = 1;
                } else if (p.type == 2) {
                    coins += 5;
                    score += 250;
                } else {
                    slide = 0;
                }

                SoundManager.effect("coin");

                pi.remove();
                session.getObjects().remove(p);
            }
        }

        if (level == 2) {
            int oilY = (roadOffset * 3) % 620;

            if ((Math.abs(playerX - 357) < 42
                    || Math.abs(playerX - 595) < 42)
                    && Math.abs(oilY - 520) < 18) {

                slide = Math.max(slide, 80);
            }
        }

        boolean coinsDone =
                levelCoins >= session.getLevel(level).coinGoal();

        boolean avoidDone =
                session.getLevel(level).avoidGoal() == 0
                || avoided >= session.getLevel(level).avoidGoal();

        boolean distanceDone = distance >= 520;

        if (level == 5 && bossHealth > 0) {
            distanceDone = false;
        }

        if (coinsDone && avoidDone && distanceDone) {
            obstacles.clear();
            pickups.clear();
            powerUps.clear();

            if (level < 5) {
                screen = Screen.LEVEL_COMPLETE;
                SoundManager.stopMusic();
                SoundManager.effect("applause");
            } else {
                screen = Screen.FINISH;
                celebration = 180;
                SoundManager.stopMusic();
                SoundManager.effect("finish-fanfare");
                recordResult();
            }
        }
    }

    /** Menyimpan hasil permainan ke papan skor MySQL satu kali per sesi. */
    private void recordResult() {
        if (resultRecorded) {
            return;
        }

        resultRecorded = true;

        try {
            controller.recordResult(
                    session.getPlayer().getName(),
                    score,
                    coins,
                    level
            );
        } catch (java.sql.SQLException
                | com.racingadventure.exception.InvalidPlayerException ex) {

            System.err.println(
                    "Papan skor MySQL belum tersimpan: " + ex.getMessage()
            );
        }
    }

    /** Mengambil data leaderboard dari database di background thread. */
    private void loadLeaderboard() {
        leaderboardEntries.clear();
        leaderboardLoading = true;
        leaderboardMessage = "Memuat leaderboard...";

        repaint();

        SwingWorker<java.util.List<LeaderboardEntry>, Void> worker =
                new SwingWorker<>() {

            @Override
            protected java.util.List<LeaderboardEntry> doInBackground()
                    throws Exception {

                return controller.getTopLeaderboard(10);
            }

            @Override
            protected void done() {
                try {
                    leaderboardEntries = get();
                    leaderboardMessage = leaderboardEntries.isEmpty()
                            ? "Belum ada skor tersimpan."
                            : "";
                } catch (Exception ex) {
                    leaderboardEntries.clear();
                    leaderboardMessage =
                            "Gagal mengambil data leaderboard.";

                    System.err.println(
                            "Gagal memuat leaderboard: " + ex.getMessage()
                    );
                }

                leaderboardLoading = false;
                repaint();
            }
        };

        worker.execute();
    }

    /** Membuka layar leaderboard dan mengambil data terbaru. */
    private void openLeaderboard() {
        screen = Screen.LEADERBOARD;
        loadLeaderboard();
    }

    /** Menyimpan progres level agar dapat dilanjutkan kemudian. */
    private void saveProgress() {
        try {
            saveService.save(
                    new GameSaveData(level, score, coins, nitro, lives, carChoice)
            );
        } catch (SaveGameException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Simpan Permainan",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void loadProgress() {
        try {
            GameSaveData data = saveService.load();

            level = data.level();
            score = data.score();
            coins = data.coins();
            nitro = data.nitro();
            lives = data.lives();
            carChoice = data.carChoice();

            resultRecorded = false;
            startLevel();

        } catch (SaveGameException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lanjutkan Permainan",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    @Override
    protected synchronized void paintComponent(Graphics raw) {
        super.paintComponent(raw);

        Graphics2D g = (Graphics2D) raw.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        if (screen == Screen.MENU) {
            drawMenu(g);
        } else if (screen == Screen.GARAGE) {
            drawGarage(g);
        } else if (screen == Screen.LEADERBOARD) {
            drawLeaderboard(g);
        } else if (screen == Screen.PLAYING || screen == Screen.PAUSED) {
            drawRace(g);

            if (screen == Screen.PAUSED) {
                drawPause(g);
            }
        } else if (screen == Screen.LEVEL_COMPLETE) {
            drawLevelComplete(g);
        } else if (screen == Screen.FINISH) {
            drawEnd(g, true);
        } else {
            drawEnd(g, false);
        }

        g.dispose();
    }

    private void background(Graphics2D g) {
        g.setPaint(new GradientPaint(
                0, 0, new Color(20, 48, 66),
                0, 680, new Color(8, 20, 34)
        ));

        g.fillRect(0, 0, 960, 680);
    }

    private void drawMenu(Graphics2D g) {
        background(g);

        g.setColor(new Color(255, 255, 255, 18));

        for (int i = 0; i < 14; i++) {
            g.fillOval((i * 97) % 960, (i * 151) % 680, 90, 90);
        }

        title(g, "RACING", "ADVENTURE");

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.setColor(new Color(191, 218, 233));

        center(g, "BALAP • HINDARI • KUMPULKAN KOIN", 350);

        drawButton(g, "MULAI BALAP", 370,
                Color.WHITE, new Color(18, 165, 126));

        drawButton(g, "GARASI MOBIL", 435,
                Color.WHITE, new Color(38, 113, 180));

        drawButton(g, "LEADERBOARD", 500,
                Color.WHITE, new Color(38, 113, 180));

        drawButton(g, "KELUAR", 565,
                Color.WHITE, new Color(65, 79, 96));

        drawCar(g, 480, 270, carColors[carChoice], 1.25f, false);

        small(g, "PANAH / A-D : KEMUDI     SPACE : NITRO", 650);
    }

    private void title(Graphics2D g, String a, String b) {
        g.setFont(new Font("SansSerif", Font.BOLD, 64));
        g.setColor(new Color(0, 0, 0, 70));

        center(g, a, 119);
        center(g, b, 184);

        g.setColor(Color.WHITE);
        center(g, a, 113);

        g.setColor(new Color(255, 196, 66));
        center(g, b, 178);
    }

    private void drawGarage(Graphics2D g) {
        background(g);

        g.setFont(new Font("SansSerif", Font.BOLD, 38));
        g.setColor(Color.WHITE);

        center(g, "GARASI MOBIL", 95);

        drawCar(g, 480, 300, carColors[carChoice], 1.8f, false);

        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.setColor(new Color(213, 229, 240));

        center(g, "PILIH WARNA MOBIL", 440);

        for (int i = 0; i < carColors.length; i++) {
            g.setColor(new Color(carColors[i]));
            g.fillRoundRect(310 + i * 85, 470, 58, 45, 15, 15);

            if (i == carChoice) {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(3));
                g.drawRoundRect(306 + i * 85, 466, 66, 53, 17, 17);
            }
        }

        drawButton(g, "KEMBALI", 565,
                Color.WHITE, new Color(65, 79, 96));

        small(g, "Klik warna untuk mengganti mobil", 635);
    }

    /** Menggambar papan skor dari data database. */
    private void drawLeaderboard(Graphics2D g) {
        background(g);

        g.setFont(new Font("SansSerif", Font.BOLD, 38));
        g.setColor(Color.WHITE);

        center(g, "LEADERBOARD", 90);

        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(new Color(255, 196, 66));

        center(g, "10 SKOR TERTINGGI", 130);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 15));

        center(g,
                "NO  PEMAIN              SKOR       KOIN    LEVEL",
                185
        );

        if (leaderboardLoading) {
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.setColor(new Color(210, 225, 238));
            center(g, "Memuat data leaderboard...", 280);

        } else if (!leaderboardMessage.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.setColor(new Color(210, 225, 238));
            center(g, leaderboardMessage, 280);

        } else {
            int y = 225;
            int rank = 1;

            for (LeaderboardEntry entry : leaderboardEntries) {
                String playerName = entry.playerName();

                if (playerName.length() > 18) {
                    playerName = playerName.substring(0, 15) + "...";
                }

                String row = String.format(
                        "%-3d %-18s %8d %8d %7d",
                        rank,
                        playerName,
                        entry.score(),
                        entry.coins(),
                        entry.levelReached()
                );

                g.setFont(new Font("Monospaced", Font.PLAIN, 15));

                if (rank == 1) {
                    g.setColor(new Color(255, 196, 66));
                } else {
                    g.setColor(new Color(220, 232, 242));
                }

                center(g, row, y);

                y += 32;
                rank++;
            }
        }

        drawButton(g, "KEMBALI", 565,
                Color.WHITE, new Color(65, 79, 96));
    }

    private void drawRace(Graphics2D g) {
        g.setColor(level == 3
                ? new Color(45, 65, 76)
                : new Color(27, 107, 72));

        g.fillRect(0, 0, 960, 680);

        g.setColor(new Color(44, 48, 57));
        g.fillRoundRect(245, -10, 470, 710, 22, 22);

        g.setColor(new Color(220, 220, 210));
        g.fillRect(260, 0, 7, 680);
        g.fillRect(693, 0, 7, 680);

        g.setColor(new Color(238, 238, 225));

        for (int y = -90 + roadOffset; y < 700; y += 90) {
            g.fillRoundRect(395, y, 8, 48, 5, 5);
            g.fillRoundRect(555, y, 8, 48, 5, 5);
        }

        if (level == 2) {
            g.setColor(new Color(25, 20, 18));
            g.fillOval(330, 330, 55, 22);
            g.fillOval(570, 190, 48, 20);
        }

        for (Obstacle o : obstacles) {
            if (o.type == 3) {
                g.setColor(new Color(180, 30, 35));
                g.fillRoundRect(o.x - 42, o.y - 42, 84, 84, 22, 22);

                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                g.drawString("BOSS " + bossHealth, o.x - 30, o.y + 5);
            } else {
                drawCar(
                        g,
                        o.x,
                        o.y,
                        o.type == 2 ? 0x2878D0
                                : o.type == 0 ? 0xE85A48 : 0xE9EEF3,
                        .82f,
                        true
                );
            }
        }

        for (Coin c : pickups) {
            g.setColor(new Color(255, 195, 45));
            g.fillOval(c.x - 15, c.y - 15, 30, 30);

            g.setColor(new Color(255, 235, 145));
            g.setStroke(new BasicStroke(3));
            g.drawOval(c.x - 9, c.y - 9, 18, 18);
        }

        for (PowerUp p : powerUps) {
            g.setColor(
                    p.type == 0 ? new Color(30, 190, 255)
                    : p.type == 1 ? new Color(40, 220, 140)
                    : p.type == 2 ? new Color(180, 100, 240)
                    : new Color(235, 160, 40)
            );

            g.fillRoundRect(p.x - 17, p.y - 17, 34, 34, 9, 9);

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));

            g.drawString(
                    p.type == 0 ? "N"
                    : p.type == 1 ? "S"
                    : p.type == 2 ? "?"
                    : "O",
                    p.x - 6,
                    p.y + 6
            );
        }

        if (invincible % 12 < 7) {
            drawCar(g, playerX, 565, carColors[carChoice], .92f, false);
        }

        if (level == 3) {
            g.setColor(new Color(190, 210, 225, 65));

            for (int i = 0; i < 100; i++) {
                int x = (i * 83 + rainTick * 7) % 960;
                int y = (i * 47 + rainTick * 13) % 680;

                g.drawLine(x, y, x - 7, y + 18);
            }
        }

        if (level == 4) {
            int policeY = 635 - (int) Math.min(115, elapsed * 2.2);

            drawCar(
                    g,
                    playerX + (int) (Math.sin(elapsed * 2) * 28),
                    policeY,
                    0x2878D0,
                    .78f,
                    true
            );

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString("POLISI!", playerX - 23, policeY + 48);
        }

        drawHud(g);

        if (slide > 0) {
            g.setColor(new Color(255, 210, 90));
            g.setFont(new Font("SansSerif", Font.BOLD, 16));

            center(g, "JALAN LICIN! MOBIL SULIT DIKENDALIKAN", 160);
        }
    }

    private void drawHud(Graphics2D g) {
        g.setColor(new Color(8, 18, 30, 225));
        g.fillRoundRect(22, 16, 916, 126, 22, 22);

        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(Color.WHITE);

        g.drawString(
                "LEVEL " + level + " / 5  -  " + levelNames[level - 1],
                45, 43
        );

        g.drawString("SKOR " + score, 45, 72);

        g.setFont(new Font("SansSerif", Font.BOLD, 14));

        g.drawString("KOIN  " + levelCoins + "/" + coinGoals[level - 1], 185, 72);
        g.drawString(
                "HINDARI  " + avoided
                + (avoidGoals[level - 1] > 0
                ? "/" + avoidGoals[level - 1] : ""),
                340, 72
        );

        g.drawString("WAKTU  " + secondsLeft + "s", 535, 72);
        g.drawString("NYAWA  " + lives + "/3", 680, 72);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(210, 222, 232));

        g.drawString("ESC : JEDA  |  SPACE : NITRO", 45, 116);

        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.setColor(Color.WHITE);

        g.drawString(shield > 0 ? "SHIELD AKTIF" : "NITRO", 700, 116);

        g.setColor(new Color(70, 83, 98));
        g.fillRoundRect(770, 104, 135, 13, 9, 9);

        g.setColor(new Color(255, 190, 53));
        g.fillRoundRect(
                770, 104,
                (int) (135 * nitro / 100.0),
                13, 9, 9
        );
    }

    private void drawCar(
            Graphics2D g, int x, int y,
            int color, float scale, boolean rival
    ) {
        Graphics2D c = (Graphics2D) g.create();

        c.translate(x, y);
        c.scale(scale, scale);

        c.setColor(new Color(0, 0, 0, 90));
        c.fillRoundRect(-27, -43, 58, 94, 16, 16);

        c.setColor(new Color(20, 22, 27));
        c.fillRoundRect(-31, -35, 9, 25, 4, 4);
        c.fillRoundRect(22, -35, 9, 25, 4, 4);
        c.fillRoundRect(-31, 17, 9, 25, 4, 4);
        c.fillRoundRect(22, 17, 9, 25, 4, 4);

        c.setColor(new Color(color));
        c.fillRoundRect(-25, -48, 50, 96, 17, 17);

        c.setColor(new Color(35, 59, 77));
        c.fillRoundRect(-17, -34, 34, 17, 7, 7);

        c.setColor(new Color(145, 205, 225, 170));
        c.fillRoundRect(-15, -32, 30, 12, 5, 5);

        c.setColor(new Color(255, 246, 194));
        c.fillRoundRect(-19, -45, 10, 5, 3, 3);
        c.fillRoundRect(9, -45, 10, 5, 3, 3);

        c.setColor(new Color(120, 24, 30));
        c.fillRoundRect(-18, 38, 9, 5, 2, 2);
        c.fillRoundRect(9, 38, 9, 5, 2, 2);

        c.dispose();
    }

    private void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 155));
        g.fillRect(0, 0, 960, 680);

        g.setFont(new Font("SansSerif", Font.BOLD, 48));
        g.setColor(Color.WHITE);

        center(g, "JEDA", 285);

        drawButton(g, "LANJUT", 360,
                Color.WHITE, new Color(18, 165, 126));

        drawButton(g, "MENU UTAMA", 435,
                Color.WHITE, new Color(65, 79, 96));
    }

    private void drawLevelComplete(Graphics2D g) {
        background(g);

        g.setFont(new Font("SansSerif", Font.BOLD, 48));
        g.setColor(new Color(255, 197, 65));

        center(g, "LEVEL " + level + " SELESAI!", 145);

        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.setColor(Color.WHITE);

        center(g, "HEBAT! MISI BERHASIL DISELESAIKAN", 205);

        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.setColor(new Color(195, 220, 235));

        center(
                g,
                "BERSIAP UNTUK LEVEL " + (level + 1)
                + " - " + levelNames[level],
                250
        );

        drawCar(g, 480, 355, carColors[carChoice], 1.35f, false);

        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.setColor(Color.WHITE);

        center(g, "SKOR: " + score + "       TOTAL KOIN: " + coins, 455);

        drawButton(g, "LANJUT LEVEL " + (level + 1), 500,
                Color.WHITE, new Color(18, 165, 126));

        drawButton(g, "KEMBALI KE MENU", 570,
                Color.WHITE, new Color(65, 79, 96));
    }

    private void drawEnd(Graphics2D g, boolean win) {
        background(g);

        if (win) {
            g.setFont(new Font("SansSerif", Font.BOLD, 58));
            g.setColor(new Color(255, 197, 65));

            center(g, "FINISH!", 180);

            g.setFont(new Font("SansSerif", Font.BOLD, 24));
            g.setColor(Color.WHITE);

            center(g, "KAMU MENAKLUKKAN 5 LEVEL!", 240);

            if (celebration > 0) {
                g.setFont(new Font("SansSerif", Font.BOLD, 28));
                g.setColor(new Color(255, 210, 80));

                center(g, "★  VICTORY!  ★", 295);
            }
        } else {
            g.setColor(new Color(120, 0, 12, 145));
            g.fillRoundRect(110, 95, 740, 440, 34, 34);

            g.setFont(new Font("SansSerif", Font.BOLD, 66));
            g.setColor(new Color(255, 65, 75));

            center(g, "GAME OVER", 180);

            g.setFont(new Font("SansSerif", Font.BOLD, 23));
            g.setColor(Color.WHITE);

            center(g, "WAKTU HABIS ATAU NYAWA KAMU HABIS!", 240);

            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.setColor(new Color(255, 190, 190));

            center(g, "LEVEL " + level + " • TABRAKAN: " + crashes, 278);
        }

        drawCar(g, 480, 340, carColors[carChoice], 1.25f, false);

        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.setColor(new Color(220, 235, 245));

        center(g, "SKOR AKHIR: " + score + "       KOIN: " + coins, 455);

        drawButton(
                g,
                win ? "MAIN LAGI" : "ULANGI LEVEL " + level,
                500,
                Color.WHITE,
                new Color(18, 165, 126)
        );

        drawButton(g, "MENU UTAMA", 570,
                Color.WHITE, new Color(65, 79, 96));
    }

    private void drawButton(
            Graphics2D g, String text, int y,
            Color fg, Color bg
    ) {
        g.setColor(new Color(0, 0, 0, 65));
        g.fillRoundRect(340, y + 5, 280, 54, 17, 17);

        g.setColor(bg);
        g.fillRoundRect(340, y, 280, 54, 17, 17);

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.setColor(fg);

        center(g, text, y + 35);
    }

    private void small(Graphics2D g, String s, int y) {
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(179, 201, 216));
        center(g, s, y);
    }

    private void center(Graphics2D g, String s, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (960 - fm.stringWidth(s)) / 2, y);
    }

    private void startNextLevel() {
        SoundManager.stopEffect("applause");
        level++;
        startLevel();
    }

    private void retryCurrentLevel() {
        lives = 3;
        resultRecorded = false;
        startLevel();
    }

    private synchronized void click(int x, int y) {

        if (screen == Screen.MENU) {
            if (y >= 370 && y < 425) {
                newGame();
            } else if (y >= 435 && y < 490) {
                screen = Screen.GARAGE;
            } else if (y >= 500 && y < 555) {
                openLeaderboard();
            } else if (y >= 565 && y < 620) {
                System.exit(0);
            }

        } else if (screen == Screen.GARAGE) {

            if (y >= 465 && y < 525 && x >= 300 && x < 740) {
                carChoice = Math.max(
                        0,
                        Math.min(4, (x - 310) / 85)
                );

                SoundManager.effect("coin");

            } else if (y >= 560 && y < 625) {
                screen = Screen.MENU;
            }

        } else if (screen == Screen.LEADERBOARD) {

            if (y >= 560 && y < 625) {
                screen = Screen.MENU;
            }

        } else if (screen == Screen.PAUSED) {

            if (y >= 350 && y < 420) {
                screen = Screen.PLAYING;
            } else if (y >= 430 && y < 495) {
                screen = Screen.MENU;
                SoundManager.startMenuMusic();
            }

        } else if (screen == Screen.LEVEL_COMPLETE) {

            if (y >= 495 && y < 560) {
                startNextLevel();
            } else if (y >= 565 && y < 630) {
                SoundManager.stopEffect("applause");
                screen = Screen.MENU;
                SoundManager.startMenuMusic();
            }

        } else if (screen == Screen.FINISH || screen == Screen.GAME_OVER) {

            if (y >= 495 && y < 560) {
                if (screen == Screen.GAME_OVER) {
                    retryCurrentLevel();
                } else {
                    newGame();
                }
            } else if (y >= 565 && y < 630) {
                screen = Screen.MENU;
                SoundManager.startMenuMusic();
            }
        }

        requestFocusInWindow();
    }

    {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                click(e.getX(), e.getY());
            }
        });
    }

    @Override
    public synchronized void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();

        if (k < keys.length) {
            keys[k] = true;
        }

        if (k == KeyEvent.VK_ESCAPE) {
            if (screen == Screen.PLAYING) {
                screen = Screen.PAUSED;
                saveProgress();
            } else if (screen == Screen.PAUSED) {
                screen = Screen.PLAYING;
            }
        }

        if (k == KeyEvent.VK_F5) {
            saveProgress();
        }

        if (k == KeyEvent.VK_F9 && screen != Screen.PLAYING) {
            loadProgress();
        }
    }

    @Override
    public synchronized void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();

        if (k < keys.length) {
            keys[k] = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
