package com.battleship.players;

import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import com.battleship.strategies.ClickTargetingStrategy;

public class HumanPlayer extends Player {

    private final ClickTargetingStrategy clickTargetingStrategy;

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
        clickTargetingStrategy.setNextTarget(coordinate);
    }
}
