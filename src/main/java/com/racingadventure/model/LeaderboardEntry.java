/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.racingadventure.model;

import java.time.LocalDateTime;

/**
 *
 * @author MARTA GABRIELLA
 */
public record LeaderboardEntry(
        String playerName,
        int score,
        int coins,
        int levelReached,
        LocalDateTime playedAt
) {
}
