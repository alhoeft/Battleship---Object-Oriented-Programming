package com.battleship.strategies;

import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;

public class ClickTargetingStrategy implements TargetingStrategy{
    private Coordinate nextTarget;

    public void setNextTarget(Coordinate coordinate){
        this.nextTarget = coordinate;
    }

    @Override
    public Coordinate chooseTarget(){
        return nextTarget;
    }


    @Override
    public void recordShot(Coordinate coordinate, ShotResult result) {}
}
