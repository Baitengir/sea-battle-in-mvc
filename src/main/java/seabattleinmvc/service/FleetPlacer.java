package seabattleinmvc.service;

import seabattleinmvc.models.Map;
import seabattleinmvc.models.Ship;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Creates boards with the standard fleet placed at random.
 */
public class FleetPlacer {
    // Largest first: big ships are the hardest to fit on a crowded board
    private static final int[] FLEET = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};

    private final Random random;

    public FleetPlacer(Random random) {
        this.random = random;
    }

    public Map createMap() {
        Map map = new Map();
        while (!placeFleet(map)) {
            map = new Map();
        }
        return map;
    }

    private boolean placeFleet(Map map) {
        for (int size : FLEET) {
            if (!placeRandomly(map, size)) {
                return false;
            }
        }
        return true;
    }

    private boolean placeRandomly(Map map, int size) {
        List<Ship> candidates = new ArrayList<>();
        for (int row = 0; row < Map.SIZE; row++) {
            for (int col = 0; col < Map.SIZE; col++) {
                candidates.add(new Ship(row, col, size, true));
                candidates.add(new Ship(row, col, size, false));
            }
        }
        Collections.shuffle(candidates, random);
        return candidates.stream().anyMatch(map::placeShip);
    }
}
