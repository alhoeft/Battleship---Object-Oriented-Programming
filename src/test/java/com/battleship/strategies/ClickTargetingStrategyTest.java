package com.battleship.strategies;

import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClickTargetingStrategyTest {

    @Test
    void recordShotTest() {
        ClickTargetingStrategy strategy = new ClickTargetingStrategy();
        Coordinate target = new Coordinate(2, 3);

        strategy.setNextTarget(target);
        strategy.recordShot(target, ShotResult.HIT);

        assertEquals(target, strategy.chooseTarget());
    }
}
