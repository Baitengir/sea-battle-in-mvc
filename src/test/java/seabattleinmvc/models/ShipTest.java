package seabattleinmvc.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipTest {

    @Test
    void horizontalShipOccupiesCellsInItsRow() {
        Ship ship = new Ship(2, 3, 3, true);

        assertTrue(ship.occupies(2, 3));
        assertTrue(ship.occupies(2, 5));
        assertFalse(ship.occupies(2, 2));
        assertFalse(ship.occupies(2, 6));
        assertFalse(ship.occupies(3, 3));
    }

    @Test
    void verticalShipOccupiesCellsInItsColumn() {
        Ship ship = new Ship(2, 3, 2, false);

        assertTrue(ship.occupies(3, 3));
        assertFalse(ship.occupies(4, 3));
        assertFalse(ship.occupies(2, 4));
    }

    @Test
    void shipSinksOnlyWhenEveryDeckIsHit() {
        Ship ship = new Ship(0, 0, 2, true);

        assertFalse(ship.hit(1, 0));
        assertTrue(ship.hit(0, 0));
        assertTrue(ship.hit(0, 0));
        assertFalse(ship.isSunk());

        assertTrue(ship.hit(0, 1));
        assertTrue(ship.isSunk());
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Ship(0, 0, 0, true));
        assertThrows(IllegalArgumentException.class, () -> new Ship(0, 0, 5, true));
        assertThrows(IllegalArgumentException.class, () -> new Ship(-1, 0, 1, true));
    }
}
