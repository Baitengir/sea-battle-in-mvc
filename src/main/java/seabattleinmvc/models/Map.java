package seabattleinmvc.models;

import java.util.ArrayList;
import java.util.List;

/**
 * One player's board: placed ships and the shots fired at them.
 */
public class Map {
    public static final int SIZE = 10;

    private final List<Ship> ships = new ArrayList<>();
    private final boolean[][] shots = new boolean[SIZE][SIZE];

    /**
     * Places the ship if it fits on the board and does not touch another ship, even diagonally.
     *
     * @return true if the ship was placed
     */
    public boolean placeShip(Ship ship) {
        int decksOnBoard = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (ship.occupies(row, col)) {
                    if (hasShipNear(row, col)) {
                        return false;
                    }
                    decksOnBoard++;
                }
            }
        }
        if (decksOnBoard != ship.getSize()) {
            return false;
        }
        ships.add(ship);
        return true;
    }

    public ShotResult shoot(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException("Shot is outside the board");
        }
        if (shots[row][col]) {
            return ShotResult.ALREADY_SHOT;
        }
        shots[row][col] = true;
        for (Ship ship : ships) {
            if (ship.hit(row, col)) {
                return ship.isSunk() ? ShotResult.SUNK : ShotResult.HIT;
            }
        }
        return ShotResult.MISS;
    }

    /**
     * @return the board as rows of cells, where true means a ship deck
     */
    public boolean[][] getShipCells() {
        boolean[][] cells = new boolean[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                for (Ship ship : ships) {
                    if (ship.occupies(row, col)) {
                        cells[row][col] = true;
                    }
                }
            }
        }
        return cells;
    }

    /**
     * @return the board as the shooter sees it: ships stay hidden until they are hit
     */
    public CellState[][] getVisibleCells() {
        CellState[][] cells = new CellState[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = visibleStateAt(row, col);
            }
        }
        return cells;
    }

    /**
     * @return true if there is at least one ship and all ships are sunk
     */
    public boolean isDefeated() {
        return !ships.isEmpty() && ships.stream().allMatch(Ship::isSunk);
    }

    private CellState visibleStateAt(int row, int col) {
        if (!shots[row][col]) {
            return CellState.UNKNOWN;
        }
        for (Ship ship : ships) {
            if (ship.occupies(row, col)) {
                return ship.isSunk() ? CellState.SUNK : CellState.HIT;
            }
        }
        return CellState.MISS;
    }

    private boolean hasShipNear(int row, int col) {
        for (Ship ship : ships) {
            for (int r = row - 1; r <= row + 1; r++) {
                for (int c = col - 1; c <= col + 1; c++) {
                    if (ship.occupies(r, c)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
