package seabattleinmvc.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapTest {

    @Test
    void placesShipsOnlyInsideTheBoard() {
        Map map = new Map();

        assertTrue(map.placeShip(new Ship(9, 6, 4, true)));
        assertFalse(map.placeShip(new Ship(0, 7, 4, true)));
        assertFalse(map.placeShip(new Ship(8, 0, 3, false)));
    }

    @Test
    void shipsMustNotOverlapOrTouch() {
        Map map = new Map();

        assertTrue(map.placeShip(new Ship(2, 2, 2, true)));
        assertFalse(map.placeShip(new Ship(2, 3, 1, true)));
        assertFalse(map.placeShip(new Ship(3, 2, 1, true)));
        assertFalse(map.placeShip(new Ship(3, 4, 1, true)));
        assertTrue(map.placeShip(new Ship(2, 5, 1, true)));
    }

    @Test
    void reportsShotResults() {
        Map map = new Map();
        map.placeShip(new Ship(0, 0, 2, true));

        assertEquals(ShotResult.MISS, map.shoot(5, 5));
        assertEquals(ShotResult.HIT, map.shoot(0, 0));
        assertEquals(ShotResult.ALREADY_SHOT, map.shoot(0, 0));
        assertEquals(ShotResult.SUNK, map.shoot(0, 1));
        assertThrows(IllegalArgumentException.class, () -> map.shoot(10, 0));
        assertThrows(IllegalArgumentException.class, () -> map.shoot(0, -1));
    }

    @Test
    void isDefeatedOnlyWhenAllShipsAreSunk() {
        Map map = new Map();
        assertFalse(map.isDefeated());

        map.placeShip(new Ship(0, 0, 1, true));
        map.placeShip(new Ship(5, 5, 1, true));
        map.shoot(0, 0);
        assertFalse(map.isDefeated());

        map.shoot(5, 5);
        assertTrue(map.isDefeated());
    }

    @Test
    void returnsShipCells() {
        Map map = new Map();
        map.placeShip(new Ship(1, 2, 2, false));

        boolean[][] cells = map.getShipCells();

        for (int row = 0; row < Map.SIZE; row++) {
            for (int col = 0; col < Map.SIZE; col++) {
                boolean expected = col == 2 && (row == 1 || row == 2);
                assertTrue(cells[row][col] == expected);
            }
        }
    }

    @Test
    void visibleCellsHideShipsUntilTheyAreHit() {
        Map map = new Map();
        map.placeShip(new Ship(0, 0, 2, true));
        assertEquals(CellState.UNKNOWN, map.getVisibleCells()[0][0]);

        map.shoot(5, 5);
        map.shoot(0, 0);
        assertEquals(CellState.MISS, map.getVisibleCells()[5][5]);
        assertEquals(CellState.HIT, map.getVisibleCells()[0][0]);
        assertEquals(CellState.UNKNOWN, map.getVisibleCells()[0][1]);

        map.shoot(0, 1);
        assertEquals(CellState.SUNK, map.getVisibleCells()[0][0]);
        assertEquals(CellState.SUNK, map.getVisibleCells()[0][1]);
    }
}
