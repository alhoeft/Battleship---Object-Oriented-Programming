package com.battleship.strategies;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class RandomTargetingStrategy implements TargetingStrategy{
    private final Random random;
    private Set<Coordinate> alreadyFired = new HashSet<>();

    public RandomTargetingStrategy(Random random) {
        this.random = random;
    }

    public Coordinate chooseTarget() {
        Coordinate target;

        do {
            int row = random.nextInt(Board.SIZE);
            int col = random.nextInt(Board.SIZE);

            target = new Coordinate(row, col);

        } while (alreadyFired.contains(target));

        return target;
    }

    @Override
    public void recordShot(Coordinate coordinate, ShotResult result) {
        alreadyFired.add(coordinate);
    }
}