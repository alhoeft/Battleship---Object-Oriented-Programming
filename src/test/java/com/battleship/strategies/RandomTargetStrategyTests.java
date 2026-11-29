package com.battleship.strategies;

import com.battleship.model.Coordinate;
import com.battleship.model.Ship;
import com.battleship.model.ShotResult;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class RandomTargetStrategyTests {
    @Test
    public void testRandomTargetStrategy(){
        List<Ship> fleet = new ArrayList<>();


    }

    @Test
    public void chooseTargetTest(){
        RandomTargetingStrategy strategy = new RandomTargetingStrategy(new Random(42));

        Coordinate target = strategy.chooseTarget();

        assertNotNull(target);
        assertTrue(target.isInBounds(10));

    }

    @Test
    public void testNoRepeatedShots(){
        RandomTargetingStrategy strategy = new RandomTargetingStrategy(new Random(42));

        Set<Coordinate> alreadyFired = new HashSet<>();

        for(int i = 0; i < 100; i++){
            Coordinate target = strategy.chooseTarget();
            assertFalse(alreadyFired.contains(target));
            alreadyFired.add(target);
            strategy.recordShot(target, ShotResult.MISS);
        }

        assertEquals(100, alreadyFired.size());
    }
}
