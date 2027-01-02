package seabattleinmvc.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Chooses the computer's next shot using only what a shooter can see.
 */
public class TargetPicker {
    private final Random random;

    public TargetPicker(Random random) {
        this.random = random;
    }

    /**
     * Finishes off a damaged ship if there is one, otherwise picks a random cell where a ship can still be.
     *
     * @return row and column of the target
     */
    public int[] pick(CellState[][] cells) {
        List<int[]> hits = new ArrayList<>();
        List<int[]> open = new ArrayList<>();
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                if (cells[row][col] == CellState.HIT) {
                    hits.add(new int[]{row, col});
                } else if (cells[row][col] == CellState.UNKNOWN && !touchesSunkShip(cells, row, col)) {
                    open.add(new int[]{row, col});
                }
            }
        }
        List<int[]> targets = hits.isEmpty()
                ? open
                : open.stream().filter(cell -> continuesShip(hits, cell)).toList();
        return targets.get(random.nextInt(targets.size()));
    }

    /**
     * All hits belong to one ship, because the computer sinks a ship before looking for the next.
     * Two hits are enough to know its direction.
     */
    private boolean continuesShip(List<int[]> hits, int[] cell) {
        boolean canBeHorizontal = hits.size() == 1 || hits.get(0)[0] == hits.get(1)[0];
        boolean canBeVertical = hits.size() == 1 || hits.get(0)[1] == hits.get(1)[1];
        return hits.stream().anyMatch(hit -> {
            int rowDistance = Math.abs(hit[0] - cell[0]);
            int colDistance = Math.abs(hit[1] - cell[1]);
            return canBeHorizontal && rowDistance == 0 && colDistance == 1
                    || canBeVertical && colDistance == 0 && rowDistance == 1;
        });
    }

    private boolean touchesSunkShip(CellState[][] cells, int row, int col) {
        for (int r = Math.max(0, row - 1); r <= Math.min(cells.length - 1, row + 1); r++) {
            for (int c = Math.max(0, col - 1); c <= Math.min(cells[r].length - 1, col + 1); c++) {
                if (cells[r][c] == CellState.SUNK) {
                    return true;
                }
            }
        }
        return false;
    }
}
