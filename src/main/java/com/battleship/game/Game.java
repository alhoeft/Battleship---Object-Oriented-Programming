package com.battleship.game;

import com.battleship.event.GameEventListener;
import com.battleship.model.*;
import com.battleship.players.BotPlayer;
import com.battleship.players.HumanPlayer;
import com.battleship.players.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs one game of Battleship: ship placement, then alternating shots
 * (human, then bot) until one fleet is sunk.
 */
public class Game {

    private final HumanPlayer human;
    private final BotPlayer bot;
    private final List<Ship> humanShipsToPlace;
    private final List<GameEventListener> listeners = new ArrayList<>();

    private GameState state = GameState.PLACING;
    private Player winner;

    public Game(HumanPlayer human, BotPlayer bot, List<Ship> humanFleet) {
        this.human = human;
        this.bot = bot;
        this.humanShipsToPlace = new ArrayList<>(humanFleet);
    }

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    /**
     * PLACING phase only. Returns false if the ship is off the board or
     * overlaps another ship. After the last ship is placed, the state
     * becomes IN_PROGRESS.
     */
    public boolean placeHumanShip(ShipType type, Coordinate start, Orientation orientation) {
        if (state != GameState.PLACING) {
            throw new IllegalStateException("All ships are already placed.");
        }

        Ship ship = findShipToPlace(type);
        if (ship == null) {
            throw new IllegalArgumentException("Your " + type + " is already placed.");
        }

        boolean placed = human.placeShip(ship, start, orientation);
        if (placed) {
            humanShipsToPlace.remove(ship);
            if (humanShipsToPlace.isEmpty()) {
                state = GameState.IN_PROGRESS;
            }
        }
        return placed;
    }

    /** The unplaced ship of this type, or null if it's already on the board. */
    private Ship findShipToPlace(ShipType type) {
        for (Ship ship : humanShipsToPlace) {
            if (ship.getType() == type) {
                return ship;
            }
        }
        return null;
    }

    /** Ship types the human still has to place, largest first. */
    public List<ShipType> shipsLeftToPlace() {
        List<ShipType> types = new ArrayList<>();
        for (Ship ship : humanShipsToPlace) {
            types.add(ship.getType());
        }
        return types;
    }

    /**
     * IN_PROGRESS phase only. Runs the human's shot, then the bot's reply
     * (unless the human just won). Returns the result of the human's shot.
     * Throws IllegalStateException if called in the wrong phase.
     */
    public ShotResult fire(Coordinate target) {
        if (state == GameState.PLACING) {
            throw new IllegalStateException("Place all your ships first.");
        }
        if (state == GameState.GAME_OVER) {
            throw new IllegalStateException("The game is over.");
        }
        if (!target.isInBounds(Board.SIZE)) {
            throw new IllegalArgumentException("That's off the board.");
        }
        if (human.hasAlreadyShotAtChosenCoordinate(target)) {
            throw new IllegalArgumentException("You already fired there.");
        }

        human.setNextTarget(target);
        ShotResult result = takeTurn(human, bot);

        if (state == GameState.IN_PROGRESS) {
            takeTurn(bot, human);
        }
        return result;
    }

    /**
     * One shot by one player. Game doesn't know or care whether the shooter
     * is the human or the bot: chooseTarget() does the right thing for each
     * (Strategy pattern + polymorphism).
     */
    private ShotResult takeTurn(Player shooter, Player opponent) {
        Coordinate target = shooter.chooseTarget();
        ShotResult result = opponent.getBoard().receiveShot(target);
        shooter.recordShot(target, result);
        notifyShot(shooter, target, result);

        if (result == ShotResult.SUNK) {
            ShipType sunkType = opponent.getBoard().getCell(target).getShip().getType();
            notifyShipSunk(opponent, sunkType);
        }

        if (opponent.hasLost()) {
            winner = shooter;
            state = GameState.GAME_OVER;
            notifyGameOver(shooter);
        }
        return result;
    }

    // ---- Observer pattern: tell every listener what happened ----

    private void notifyShot(Player shooter, Coordinate target, ShotResult result) {
        for (GameEventListener listener : listeners) {
            listener.onShot(shooter, target, result);
        }
    }

    private void notifyShipSunk(Player owner, ShipType type) {
        for (GameEventListener listener : listeners) {
            listener.onShipSunk(owner, type);
        }
    }

    private void notifyGameOver(Player winner) {
        for (GameEventListener listener : listeners) {
            listener.onGameOver(winner);
        }
    }

    public GameState getState() {
        return state;
    }

    /** The winning player, or null until the game is over. */
    public Player getWinner() {
        return winner;
    }

    public HumanPlayer getHuman() {
        return human;
    }

    public BotPlayer getBot() {
        return bot;
    }
}