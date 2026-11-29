package com.battleship.players;

import com.battleship.model.*;
import com.battleship.strategies.ClickTargetingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HumanPlayerTest {

    private HumanPlayer human;

    @BeforeEach
    void setUp() {
        human = new HumanPlayer(
                "Human",
                new ClickTargetingStrategy()
        );
    }

    @Test
    void chooseTargetTest() {
        Coordinate target = new Coordinate(2, 3);

        human.setNextTarget(target);

        assertEquals(target, human.chooseTarget());
    }

    @Test
    void changeTargetTest() {
        Coordinate first = new Coordinate(2, 3);
        Coordinate second = new Coordinate(5, 6);

        human.setNextTarget(first);
        assertEquals(first, human.chooseTarget());

        human.setNextTarget(second);
        assertEquals(second, human.chooseTarget());
    }

    @Test
    void placeShipTest() {
        Ship ship = new Ship(ShipType.DESTROYER);
        Coordinate coordinate = new Coordinate(0, 0);

        assertTrue(human.placeShip(
                ship, coordinate, Orientation.HORIZONTAL));

        assertTrue(human.getBoard().getCell(coordinate).hasShip());
        assertEquals(1, human.getBoard().getShips().size());
    }

    @Test
    void invalidPlacementTest() {
        Ship ship = new Ship(ShipType.CARRIER);
        Coordinate coordinate = new Coordinate(0, 8);

        assertFalse(human.placeShip(
                ship, coordinate, Orientation.HORIZONTAL));

        assertTrue(human.getBoard().getShips().isEmpty());
    }

    @Test
    void recordShotTest() {
        Coordinate target = new Coordinate(3, 3);

        assertFalse(human.hasAlreadyShotAtChosenCoordinate(target));

        human.recordShot(target, ShotResult.HIT);

        assertTrue(human.hasAlreadyShotAtChosenCoordinate(target));
    }
}