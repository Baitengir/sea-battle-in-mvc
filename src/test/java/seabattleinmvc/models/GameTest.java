package seabattleinmvc.models;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private final Map playerMap = new Map();
    private final Map computerMap = new Map();
    private final Game game = new Game(playerMap, computerMap, new Random(1));

    GameTest() {
        playerMap.placeShip(new Ship(0, 0, 4, true));
        playerMap.placeShip(new Ship(5, 0, 4, true));
        computerMap.placeShip(new Ship(9, 8, 2, true));
    }

    @Test
    void computerShootsUntilItMissesAfterPlayerMiss() {
        game.shoot(0, 0);

        assertEquals(1, count(playerMap, CellState.MISS));
    }

    @Test
    void hitAndRepeatedShotKeepTheTurn() {
        game.shoot(9, 8);
        game.shoot(9, 8);

        assertEquals(100, count(playerMap, CellState.UNKNOWN));
    }

    @Test
    void sinkingAllShipsWins() {
        game.shoot(9, 8);
        assertFalse(game.isWon());

        game.shoot(9, 9);
        assertTrue(game.isWon());
        assertFalse(game.isLost());
    }

    @Test
    void computerWinsIfPlayerKeepsMissingAndThenShotsAreIgnored() {
        // 98 misses give the computer more turns than there are empty cells on the player's board
        for (int cell = 0; cell < 98; cell++) {
            game.shoot(cell / Map.SIZE, cell % Map.SIZE);
        }
        assertTrue(game.isLost());

        game.shoot(9, 8);
        assertEquals(0, count(computerMap, CellState.HIT));
    }

    private long count(Map map, CellState state) {
        return Arrays.stream(map.getVisibleCells()).flatMap(Arrays::stream).filter(cell -> cell == state).count();
    }
}
