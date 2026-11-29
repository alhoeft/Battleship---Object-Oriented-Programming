package com.battleship.players;

import com.battleship.model.Coordinate;
import com.battleship.model.FleetFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PlayerFactoryTest {

    private PlayerFactory factory;

    @BeforeEach
    void setUp() {
        factory = new PlayerFactory(
                new FleetFactory(),
                new Random(42)
        );
    }

    @Test
    void createBotTest() {
        BotPlayer bot = factory.createBot();

        assertNotNull(bot);
        assertEquals("Bot", bot.getName());
    }

    @Test
    void botFleetPlacementTest() {
        BotPlayer bot = factory.createBot();

        assertEquals(5, bot.getBoard().getShips().size());
    }

    @Test
    void botTargetingTest() {
        BotPlayer bot = factory.createBot();

        Coordinate target = bot.chooseTarget();

        assertNotNull(target);
        assertTrue(target.isInBounds(10));
    }

    @Test
    void createHumanTest() {
        HumanPlayer human = factory.createHuman("Player");

        assertNotNull(human);
        assertEquals("Player", human.getName());
    }

    @Test
    void humanEmptyBoardTest() {
        HumanPlayer human = factory.createHuman("Player");

        assertTrue(human.getBoard().getShips().isEmpty());
    }

    @Test
    void humanTargetingTest() {
        HumanPlayer human = factory.createHuman("Player");

        Coordinate target = new Coordinate(2, 3);

        human.setNextTarget(target);

        assertEquals(target, human.chooseTarget());
    }
}