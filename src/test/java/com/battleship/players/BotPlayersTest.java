package com.battleship.players;

import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;
import com.battleship.strategies.RandomTargetingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BotPlayerTest {

    private BotPlayer bot;

    @BeforeEach
    void setUp() {
        bot = new BotPlayer(
                "Bot",
                new RandomTargetingStrategy(new Random(42)),
                null
        );
    }

    @Test
    void chooseTargetTest() {
        Coordinate target = bot.chooseTarget();

        assertNotNull(target);
        assertTrue(target.isInBounds(10));
    }

    @Test
    void recordShotTest() {
        Coordinate target = bot.chooseTarget();

        assertFalse(bot.hasAlreadyShotAtChosenCoordinate(target));

        bot.recordShot(target, ShotResult.MISS);

        assertTrue(bot.hasAlreadyShotAtChosenCoordinate(target));
    }

    @Test
    void noRepeatedShotsTest() {
        Set<Coordinate> fired = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            Coordinate target = bot.chooseTarget();

            assertTrue(target.isInBounds(10));
            assertFalse(fired.contains(target));

            fired.add(target);
            bot.recordShot(target, ShotResult.MISS);
        }

        assertEquals(100, fired.size());
    }
}