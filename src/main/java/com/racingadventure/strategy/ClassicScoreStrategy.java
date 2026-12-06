package com.racingadventure.strategy;
/** Skor klasik: skor permainan ditambah bonus koin. */

public class ClassicScoreStrategy implements ScoreStrategy {
    @Override public int calculate(int baseScore, int coins, int levelReached) { return baseScore + coins * 10; }
}
