package com.battleship.service;

import com.battleship.dto.GameStateResponse;
import com.battleship.event.ConsoleGameLogger;
import com.battleship.event.MessageLog;
import com.battleship.game.Game;
import com.battleship.model.Coordinate;
import com.battleship.model.FleetFactory;
import com.battleship.model.Orientation;
import com.battleship.model.ShipType;
import com.battleship.players.BotPlayer;
import com.battleship.players.HumanPlayer;
import com.battleship.players.PlayerFactory;
import org.springframework.stereotype.Service;

/**
 * Holds the one active game between requests and turns each move into the
 * JSON state the front end draws.
 *
 * Rejected moves never crash the request: Game throws an exception with a
 * player-friendly message, and we return the current state with that
 * message in the "error" field.
 */
@Service
public class GameService {

    private final PlayerFactory playerFactory;
    private final FleetFactory fleetFactory;

    private Game game;
    private MessageLog messageLog;

    // Constructor injection: Spring passes in the beans from GameConfig.
    public GameService(PlayerFactory playerFactory, FleetFactory fleetFactory) {
        this.playerFactory = playerFactory;
        this.fleetFactory = fleetFactory;
        newGame();
    }

    public GameStateResponse newGame() {
        HumanPlayer human = playerFactory.createHuman("Player");
        BotPlayer bot = playerFactory.createBot();
        game = new Game(human, bot, fleetFactory.createStandardFleet());

        // Observer pattern: both listeners hear about every shot, sink and win.
        messageLog = new MessageLog();
        game.addListener(messageLog);
        game.addListener(new ConsoleGameLogger());

        return getState();
    }

    public GameStateResponse placeShip(ShipType type, int row, int col, Orientation orientation) {
        try {
            boolean placed = game.placeHumanShip(type, new Coordinate(row, col), orientation);
            if (!placed) {
                return getState().withError("Ship doesn't fit there.");
            }
            return getState();
        } catch (IllegalStateException | IllegalArgumentException e) {
            return getState().withError(e.getMessage());
        }
    }

    public GameStateResponse fire(int row, int col) {
        try {
            game.fire(new Coordinate(row, col));
            return getState();
        } catch (IllegalStateException | IllegalArgumentException e) {
            return getState().withError(e.getMessage());
        }
    }

    public GameStateResponse getState() {
        return GameStateResponse.from(game, messageLog);
    }
}