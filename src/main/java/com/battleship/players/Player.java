package com.battleship.players;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.Ship;
import com.battleship.model.ShotResult;
import com.battleship.strategies.PlacementStrategy;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

public abstract class Player {
    private String name;
    private Board board;
    private Map<Coordinate, ShotResult> shotHistory = new HashMap<>();
    private PlacementStrategy placementStrategy;

    public Player(String name, PlacementStrategy placementStrategy) {
        this.name = name;
        this.board = new Board();
        this.placementStrategy = placementStrategy;
    }

    public Player(String name) {
        this(name, null);
    }

    public String getName() {
        return name;
    }

    public Board getBoard() {
        return board;
    }

    public abstract Coordinate chooseTarget();

    public void recordShot(Coordinate coordinate, ShotResult result) {
        if (result != ShotResult.ALREADY_FIRED) {
            shotHistory.put(coordinate, result);
        }
    }

    public boolean hasLost(){
        return board.allShipsSunk();
    }

    public boolean hasAlreadyShotAtChosenCoordinate(Coordinate coordinate) {
        return shotHistory.containsKey(coordinate);
    }

    public void placeFleet(List<Ship> fleet) {
        if (placementStrategy == null) {
            throw new IllegalStateException("No placement strategy assigned");
        }

        placementStrategy.placeFleet(board, fleet);
    }
}