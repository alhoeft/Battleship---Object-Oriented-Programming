package com.battleship.players;

import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;
import com.battleship.strategies.PlacementStrategy;
import com.battleship.strategies.TargetingStrategy;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class BotPlayer extends Player {
    private TargetingStrategy targetingStrategy;
    private PlacementStrategy placementStrategy;
    private Map<Coordinate, ShotResult> shotHistory = new HashMap<>();

    public BotPlayer(String name, TargetingStrategy targetingStrategy, PlacementStrategy placementStrategy) {
        super(name, placementStrategy);
        this.targetingStrategy = targetingStrategy;
    }

    @Override
    public Coordinate chooseTarget() {
        return targetingStrategy.chooseTarget();
    }

    @Override
    public void recordShot(Coordinate coordinate, ShotResult result) {
        super.recordShot(coordinate, result);
        targetingStrategy.recordShot(coordinate, result);
    }
}
