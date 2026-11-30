package com.battleship.game;

import com.battleship.event.GameEventListener;
import com.battleship.model.*;
import com.battleship.players.Player;
import com.battleship.players.PlayerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Game game;

    @BeforeEach
    void setUp() {
        // Seeded Random, so the bot places and fires the same way every run.
        PlayerFactory factory = new PlayerFactory(new FleetFactory(), new Random(42));
        game = new Game(factory.createHuman("Player"), factory.createBot(),
                new FleetFactory().createStandardFleet());
    }

    /** Places all 5 human ships on rows 0, 2, 4, 6 and 8. */
    private void placeAllShips() {
        int row = 0;
        for (ShipType type : ShipType.values()) {
            game.placeHumanShip(type, new Coordinate(row, 0), Orientation.HORIZONTAL);
            row += 2;
        }
    }

    /** Fires only at cells that hold a bot ship, so the human wins in 17 shots. */
    private void sinkBotFleet() {
        Board botBoard = game.getBot().getBoard();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Coordinate cell = new Coordinate(row, col);
                if (botBoard.getCell(cell).hasShip() && game.getState() == GameState.IN_PROGRESS) {
                    game.fire(cell);
                }
            }
        }
    }

    // Test 6 in DESIGN.md
    @Test
    void sinkingWholeFleet_endsGameWithCorrectWinner() {
        placeAllShips();

        sinkBotFleet();

        assertEquals(GameState.GAME_OVER, game.getState());
        assertTrue(game.getBot().hasLost());
        assertSame(game.getHuman(), game.getWinner());
    }

    // Test 7 in DESIGN.md
    @Test
    void firingDuringPlacement_isRejected() {
        game.placeHumanShip(ShipType.CARRIER, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertThrows(IllegalStateException.class, () -> game.fire(new Coordinate(5, 5)));
        assertEquals(GameState.PLACING, game.getState());
    }

    // Test 9 in DESIGN.md
    @Test
    void listeners_receiveShotSunkAndGameOverEvents() {
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        placeAllShips();

        sinkBotFleet();

        // 17 human shots, plus a bot reply after every shot except the winning one.
        assertEquals(17 + 16, listener.shots.size());
        assertEquals(5L, listener.shipsSunkBelongingTo(game.getBot()));
        assertEquals(List.of(game.getHuman()), listener.winners);
    }

    @Test
    void placingLastShip_startsTheGame() {
        assertEquals(GameState.PLACING, game.getState());

        placeAllShips();

        assertEquals(GameState.IN_PROGRESS, game.getState());
        assertTrue(game.shipsLeftToPlace().isEmpty());
    }

    @Test
    void shipOffTheEdge_isNotPlaced() {
        boolean placed = game.placeHumanShip(ShipType.CARRIER, new Coordinate(0, 8), Orientation.HORIZONTAL);

        assertFalse(placed);
        assertEquals(5, game.shipsLeftToPlace().size());
    }

    @Test
    void firingAtSameCellTwice_isRejectedWithoutABotTurn() {
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        placeAllShips();
        game.fire(new Coordinate(5, 5));

        assertThrows(IllegalArgumentException.class, () -> game.fire(new Coordinate(5, 5)));
        assertEquals(2, listener.shots.size()); // only the first shot and its bot reply
    }

    /** A fake listener that just records what it hears, to check Game notifies it. */
    private static class RecordingListener implements GameEventListener {
        final List<ShotResult> shots = new ArrayList<>();
        final List<Player> sunkShipOwners = new ArrayList<>();
        final List<Player> winners = new ArrayList<>();

        @Override
        public void onShot(Player shooter, Coordinate target, ShotResult result) {
            shots.add(result);
        }

        @Override
        public void onShipSunk(Player owner, ShipType type) {
            sunkShipOwners.add(owner);
        }

        long shipsSunkBelongingTo(Player owner) {
            return sunkShipOwners.stream().filter(p -> p == owner).count();
        }

        @Override
        public void onGameOver(Player winner) {
            winners.add(winner);
        }
    }
}