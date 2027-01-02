package seabattleinmvc.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A game against the computer. A hit gives another shot, a miss passes the turn.
 */
public class Game {
    private final Map playerMap;
    private final Map computerMap;
    private final Random random;

    public Game(Map playerMap, Map computerMap, Random random) {
        this.playerMap = playerMap;
        this.computerMap = computerMap;
        this.random = random;
    }

    /**
     * Fires the player's shot. After a miss the computer shoots until it misses too.
     * Shots are ignored once the game is over.
     */
    public void shoot(int row, int col) {
        if (isWon() || isLost()) {
            return;
        }
        if (computerMap.shoot(row, col) == ShotResult.MISS) {
            computerTurn();
        }
    }

    public boolean isWon() {
        return computerMap.isDefeated();
    }

    public boolean isLost() {
        return playerMap.isDefeated();
    }

    public Map getPlayerMap() {
        return playerMap;
    }

    public Map getComputerMap() {
        return computerMap;
    }

    private void computerTurn() {
        ShotResult result;
        do {
            int[] target = randomTarget();
            result = playerMap.shoot(target[0], target[1]);
        } while (result != ShotResult.MISS && !isLost());
    }

    private int[] randomTarget() {
        CellState[][] cells = playerMap.getVisibleCells();
        List<int[]> targets = new ArrayList<>();
        for (int row = 0; row < Map.SIZE; row++) {
            for (int col = 0; col < Map.SIZE; col++) {
                if (cells[row][col] == CellState.UNKNOWN) {
                    targets.add(new int[]{row, col});
                }
            }
        }
        return targets.get(random.nextInt(targets.size()));
    }
}
