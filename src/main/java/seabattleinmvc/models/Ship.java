package seabattleinmvc.models;

import java.util.HashSet;
import java.util.Set;

/**
 * A straight ship on the board. The start cell is its top-left deck.
 */
public class Ship {
    public static final int MAX_SIZE = 4;

    private final int row;
    private final int col;
    private final int size;
    private final boolean horizontal;
    private final Set<Integer> hitDecks = new HashSet<>();

    public Ship(int row, int col, int size, boolean horizontal) {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Ship coordinates must not be negative");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("Ship size must be from 1 to " + MAX_SIZE);
        }
        this.row = row;
        this.col = col;
        this.size = size;
        this.horizontal = horizontal;
    }

    public boolean occupies(int row, int col) {
        return deckAt(row, col) >= 0;
    }

    /**
     * Registers a shot at the given cell.
     *
     * @return true if the shot hit this ship, including a repeated hit on the same deck
     */
    public boolean hit(int row, int col) {
        int deck = deckAt(row, col);
        if (deck < 0) {
            return false;
        }
        hitDecks.add(deck);
        return true;
    }

    public boolean isSunk() {
        return hitDecks.size() == size;
    }

    public int getSize() {
        return size;
    }

    private int deckAt(int row, int col) {
        int along = horizontal ? col - this.col : row - this.row;
        int across = horizontal ? row - this.row : col - this.col;
        return across == 0 && along >= 0 && along < size ? along : -1;
    }
}
