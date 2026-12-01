package com.battleship.strategies;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HuntTargetingStrategyTest {

    private HuntTargetingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new HuntTargetingStrategy(new Random(42));
    }

    @Test
    void afterAHit_firesAtTheFourNeighbors() {
        strategy.recordShot(new Coordinate(5, 5), ShotResult.HIT);

        Set<Coordinate> next = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            Coordinate target = strategy.chooseTarget();
            next.add(target);
            strategy.recordShot(target, ShotResult.MISS);
        }

        assertEquals(Set.of(new Coordinate(4, 5), new Coordinate(6, 5),
                new Coordinate(5, 4), new Coordinate(5, 6)), next);
    }

    @Test
    void hitInTheCorner_onlyTriesNeighborsOnTheBoard() {
        strategy.recordShot(new Coordinate(0, 0), ShotResult.HIT);

        Coordinate first = strategy.chooseTarget();
        strategy.recordShot(first, ShotResult.MISS);
        Coordinate second = strategy.chooseTarget();

        assertEquals(Set.of(new Coordinate(1, 0), new Coordinate(0, 1)), Set.of(first, second));
    }

    @Test
    void withNoHits_huntsOnCheckerboardCells() {
        for (int i = 0; i < 20; i++) {
            Coordinate target = strategy.chooseTarget();
            assertEquals(0, (target.row() + target.col()) % 2);
            strategy.recordShot(target, ShotResult.MISS);
        }
    }

    @Test
    void neverFiresAtTheSameCellTwice() {
        Set<Coordinate> fired = new HashSet<>();
        for (int i = 0; i < Board.SIZE * Board.SIZE; i++) {
            Coordinate target = strategy.chooseTarget();
            assertTrue(fired.add(target), "repeated " + target);
            assertTrue(target.isInBounds(Board.SIZE));
            // Pretend every third shot hits, so target mode gets exercised too.
            strategy.recordShot(target, i % 3 == 0 ? ShotResult.HIT : ShotResult.MISS);
        }
        assertEquals(100, fired.size());
    }
}