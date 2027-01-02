package seabattleinmvc.models;

import java.util.Random;

/**
 * A game against the computer. A hit gives another shot, a miss passes the turn.
 */
public class Game {
    private final Map playerMap;
    private final Map computerMap;
    private final TargetPicker targetPicker;

    public Game(Map playerMap, Map computerMap, Random random) {
        this.playerMap = playerMap;
        this.computerMap = computerMap;
        this.targetPicker = new TargetPicker(random);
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
            int[] target = targetPicker.pick(playerMap.getVisibleCells());
            result = playerMap.shoot(target[0], target[1]);
        } while (result != ShotResult.MISS && !isLost());
    }
}
