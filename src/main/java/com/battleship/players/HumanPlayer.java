package com.battleship.players;

import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import com.battleship.strategies.ClickTargetingStrategy;
import com.battleship.strategies.PlacementStrategy;
import com.battleship.strategies.TargetingStrategy;

public class HumanPlayer extends Player {

    private final ClickTargetingStrategy clickTargetingStrategy;
    private PlacementStrategy placementStrategy;
    private Coordinate nextTarget;

    public HumanPlayer(String name, ClickTargetingStrategy clickTargetingStrategy) {
        super(name);
        this.clickTargetingStrategy = clickTargetingStrategy;
    }

    public boolean placeShip(Ship ship, Coordinate coordinate, Orientation orientation) {
        return getBoard().placeShip(ship, coordinate, orientation);
    }

    @Override
    public Coordinate chooseTarget() {
        return clickTargetingStrategy.chooseTarget();
    }

    public void setNextTarget(Coordinate coordinate){
        this.nextTarget = coordinate;
    }
}
