package com.battleship.strategies;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.ShotResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * A smarter bot that plays like a person:
 *
 * HUNT mode:   no leads, so fire at a random unused cell. Only checkerboard
 *              cells are picked, since every ship is at least 2 long and
 *              must cover one of them. That halves the cells to search.
 * TARGET mode: after a hit, fire at the cells next to it (up, down, left,
 *              right). Every new hit adds its neighbors too, so the bot
 *              follows the ship along its length. Once there are no
 *              neighbors left to try, it goes back to hunting.
 */
public class HuntTargetingStrategy implements TargetingStrategy {

    private final Random random;
    private final Set<Coordinate> alreadyFired = new HashSet<>();
    private final Deque<Coordinate> cellsToTry = new ArrayDeque<>();

    public HuntTargetingStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Coordinate chooseTarget() {
        // TARGET mode: follow up on an earlier hit.
        while (!cellsToTry.isEmpty()) {
            Coordinate next = cellsToTry.poll();
            if (!alreadyFired.contains(next)) {
                return next;
            }
        }
        // HUNT mode: random checkerboard cell (or any cell if those run out).
        return randomUnusedCell();
    }

    @Override
    public void recordShot(Coordinate coordinate, ShotResult result) {
        alreadyFired.add(coordinate);

        // Keep following leads after a sink: a neighbor might belong to a
        // different ship that was hit along the way.
        if (result == ShotResult.HIT || result == ShotResult.SUNK) {
            addNeighbors(coordinate);
        }
    }

    private void addNeighbors(Coordinate hit) {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : directions) {
            Coordinate neighbor = new Coordinate(hit.row() + d[0], hit.col() + d[1]);
            if (neighbor.isInBounds(Board.SIZE) && !alreadyFired.contains(neighbor)) {
                cellsToTry.add(neighbor);
            }
        }
    }

    private Coordinate randomUnusedCell() {
        List<Coordinate> checkerboard = new ArrayList<>();
        List<Coordinate> anyCell = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Coordinate cell = new Coordinate(row, col);
                if (!alreadyFired.contains(cell)) {
                    anyCell.add(cell);
                    if ((row + col) % 2 == 0) {
                        checkerboard.add(cell);
                    }
                }
            }
        }
        List<Coordinate> choices = checkerboard.isEmpty() ? anyCell : checkerboard;
        return choices.get(random.nextInt(choices.size()));
    }
}