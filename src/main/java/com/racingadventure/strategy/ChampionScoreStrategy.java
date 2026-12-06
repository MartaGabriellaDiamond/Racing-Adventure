package com.racingadventure.strategy;
/** Skor tantangan: bonus penyelesaian level ditambahkan pada skor klasik. */

public class ChampionScoreStrategy implements ScoreStrategy {
    @Override public int calculate(int baseScore, int coins, int levelReached) { return baseScore + coins * 10 + levelReached * 100; }
}
