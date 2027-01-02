package seabattleinmvc.models;

import org.junit.jupiter.api.Test;
import seabattleinmvc.service.FleetPlacer;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

class TargetPickerTest {
    private final Map map = new Map();

    @Test
    void afterOneHitTriesAllFourNeighbours() {
        map.placeShip(new Ship(4, 4, 3, true));
        map.shoot(4, 4);

        assertEquals(Set.of("3,4", "5,4", "4,3", "4,5"), possibleTargets());
    }

    @Test
    void afterTwoHitsFollowsTheShipDirection() {
        map.placeShip(new Ship(4, 4, 3, false));
        map.shoot(4, 4);
        map.shoot(5, 4);

        assertEquals(Set.of("3,4", "6,4"), possibleTargets());
    }

    @Test
    void skipsCellsAroundSunkShip() {
        map.placeShip(new Ship(0, 0, 1, true));
        map.shoot(0, 0);

        Set<String> targets = possibleTargets();

        assertEquals(96, targets.size());
        assertFalse(targets.contains("0,1"));
        assertFalse(targets.contains("1,0"));
        assertFalse(targets.contains("1,1"));
    }

    @Test
    void sinksAnyFleetWithoutWastingShots() {
        for (int seed = 0; seed < 200; seed++) {
            Random random = new Random(seed);
            Map fleet = new FleetPlacer(random).createMap();
            TargetPicker picker = new TargetPicker(random);

            int shots = 0;
            while (!fleet.isDefeated()) {
                int[] target = picker.pick(fleet.getVisibleCells());
                assertNotEquals(ShotResult.ALREADY_SHOT, fleet.shoot(target[0], target[1]));
                shots++;
            }
            assertTrue(shots <= 100);
        }
    }

    private Set<String> possibleTargets() {
        TargetPicker picker = new TargetPicker(new Random(1));
        Set<String> targets = new TreeSet<>();
        for (int i = 0; i < 5000; i++) {
            int[] target = picker.pick(map.getVisibleCells());
            targets.add(target[0] + "," + target[1]);
        }
        return targets;
    }
}
