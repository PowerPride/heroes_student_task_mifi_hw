package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
    private int number = 1;

    private Unit createUnit(int x, int y) {
        return new Unit("Archer " + number++, "Archer", 10, 2, 20, "Ranged combat", new HashMap<>(), new HashMap<>(), x, y);
    }

    private void checkTargets(boolean isLeftArmyTarget, List<Unit> units, Unit... expected) {
        int startX = isLeftArmyTarget ? 0 : 24;
        List<List<Unit>> unitsByRow = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

        for (Unit unit : units) {
            unitsByRow.get(unit.getxCoordinate() - startX).add(unit);
        }

        List<Unit> result = finder.getSuitableUnits(unitsByRow, isLeftArmyTarget);

        assertNotNull(result);
        assertEquals(expected.length, result.size());
        for (Unit unit : expected) {
            assertTrue(result.contains(unit), "Нет цели " + unit.getName());
        }
    }

    @Test
    void leftArmy() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(1, 5);

        checkTargets(true, List.of(first, second), second);
    }

    @Test
    void rightArmy() {
        Unit first = createUnit(25, 5);
        Unit second = createUnit(26, 5);

        checkTargets(false, List.of(first, second), first);
    }

    @Test
    void leftArmyWithGap() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(2, 5);

        checkTargets(true, List.of(first, second), first, second);
    }

    @Test
    void rightArmyWithGap() {
        Unit first = createUnit(24, 5);
        Unit second = createUnit(26, 5);

        checkTargets(false, List.of(first, second), first, second);
    }

    @Test
    void fullLeftRow() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(1, 5);
        Unit third = createUnit(2, 5);

        checkTargets(true, List.of(first, second, third), third);
    }

    @Test
    void fullRightRow() {
        Unit first = createUnit(24, 5);
        Unit second = createUnit(25, 5);
        Unit third = createUnit(26, 5);

        checkTargets(false, List.of(first, second, third), first);
    }

    @Test
    void deadUnit() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(1, 5);
        second.setAlive(false);

        checkTargets(true, List.of(first, second), first);
    }

    @Test
    void deadBetweenLeftUnits() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(1, 5);
        Unit third = createUnit(2, 5);
        second.setAlive(false);

        checkTargets(true, List.of(first, second, third), first, third);
    }

    @Test
    void deadBetweenRightUnits() {
        Unit first = createUnit(24, 5);
        Unit second = createUnit(25, 5);
        Unit third = createUnit(26, 5);
        second.setAlive(false);

        checkTargets(false, List.of(first, second, third), first, third);
    }

    @Test
    void verticalNeighbours() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(0, 6);

        checkTargets(true, List.of(first, second), first, second);
    }

    @Test
    void diagonalNeighbours() {
        Unit first = createUnit(0, 5);
        Unit second = createUnit(1, 6);

        checkTargets(true, List.of(first, second), first, second);
    }

    @Test
    void differentRows() {
        Unit first = createUnit(0, 0);
        Unit second = createUnit(1, 0);
        Unit third = createUnit(1, 20);
        Unit fourth = createUnit(2, 20);

        checkTargets(true, List.of(first, second, third, fourth), second, fourth);
    }

    @Test
    void emptyArmy() {
        checkTargets(true, List.of());
    }

    @Test
    void allDead() {
        Unit first = createUnit(24, 5);
        Unit second = createUnit(25, 5);
        first.setAlive(false);
        second.setAlive(false);

        checkTargets(false, List.of(first, second));
    }
}
