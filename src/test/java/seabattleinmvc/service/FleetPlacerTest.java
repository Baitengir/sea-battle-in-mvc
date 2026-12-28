package seabattleinmvc.service;

import org.junit.jupiter.api.Test;
import seabattleinmvc.models.Map;
import seabattleinmvc.models.ShotResult;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class FleetPlacerTest {

    @Test
    void placesTheWholeFleet() {
        for (int seed = 0; seed < 200; seed++) {
            Map map = new FleetPlacer(new Random(seed)).createMap();

            String shots = shootEverywhere(map);

            assertEquals(10L, shots.chars().filter(c -> c == 'S').count());
            assertEquals(10L, shots.chars().filter(c -> c == 'H').count());
            assertTrue(map.isDefeated());
        }
    }

    @Test
    void differentSeedsGiveDifferentBoards() {
        String first = shootEverywhere(new FleetPlacer(new Random(1)).createMap());
        String second = shootEverywhere(new FleetPlacer(new Random(2)).createMap());

        assertFalse(first.equals(second));
    }

    /** Fires at every cell and returns the first letter of each result. */
    private String shootEverywhere(Map map) {
        StringBuilder results = new StringBuilder();
        for (int row = 0; row < Map.SIZE; row++) {
            for (int col = 0; col < Map.SIZE; col++) {
                ShotResult result = map.shoot(row, col);
                results.append(result.name().charAt(0));
            }
        }
        return results.toString();
    }
}
