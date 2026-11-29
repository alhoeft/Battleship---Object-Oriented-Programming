package com.battleship.players;

import com.battleship.model.*;
import com.battleship.strategies.ClickTargetingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new HumanPlayer(
                "Player",
                new ClickTargetingStrategy()
        );
    }

    @Test
    void getNameTest() {
        assertEquals("Player", player.getName());
    }

    @Test
    void getBoardTest() {
        assertNotNull(player.getBoard());
        assertTrue(player.getBoard().getShips().isEmpty());
    }

    @Test
    void recordShotTest() {
        Coordinate coordinate = new Coordinate(2, 3);

        player.recordShot(coordinate, ShotResult.HIT);

        assertTrue(
                player.hasAlreadyShotAtChosenCoordinate(coordinate));
    }

    @Test
    void alreadyFiredNotRecordedTest() {
        Coordinate coordinate = new Coordinate(2, 3);

        player.recordShot(coordinate, ShotResult.ALREADY_FIRED);

        assertFalse(
                player.hasAlreadyShotAtChosenCoordinate(coordinate));
    }

    @Test
    void hasAlreadyShotTest() {
        Coordinate first = new Coordinate(2, 3);
        Coordinate second = new Coordinate(4, 5);

        player.recordShot(first, ShotResult.MISS);

        assertTrue(player.hasAlreadyShotAtChosenCoordinate(first));
        assertFalse(player.hasAlreadyShotAtChosenCoordinate(second));
    }

    @Test
    void hasNotLostTest() {
        player.getBoard().placeShip(
                new Ship(ShipType.DESTROYER),
                new Coordinate(0, 0),
                Orientation.HORIZONTAL
        );

        assertFalse(player.hasLost());
    }

    @Test
    void hasLostTest() {
        player.getBoard().placeShip(
                new Ship(ShipType.DESTROYER),
                new Coordinate(0, 0),
                Orientation.HORIZONTAL
        );

        player.getBoard().receiveShot(new Coordinate(0, 0));
        player.getBoard().receiveShot(new Coordinate(0, 1));

        assertTrue(player.hasLost());
    }

    @Test
    void noPlacementStrategyTest() {
        assertThrows(IllegalStateException.class,
                () -> player.placeFleet(new ArrayList<>()));
    }
}