package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
    private int number = 1;

    private Unit createUnit(int x, int y) {
        return new Unit("Knight " + number++, "Knight", 30, 5, 50,
                "Close combat", new HashMap<>(), new HashMap<>(), x, y);
    }

    private void checkPath(Unit start, Unit target, List<Unit> units, int expectedSize) {
        List<Edge> path = finder.getTargetPath(start, target, units);

        assertNotNull(path, "getTargetPath() вернул null");
        assertEquals(expectedSize, path.size(), "Количество клеток в пути");
        if (path.isEmpty()) {
            return;
        }

        Edge first = path.get(0);
        Edge last = path.get(path.size() - 1);
        assertEquals(start.getxCoordinate(), first.getX());
        assertEquals(start.getyCoordinate(), first.getY());
        assertEquals(target.getxCoordinate(), last.getX());
        assertEquals(target.getyCoordinate(), last.getY());

        for (int i = 1; i < path.size(); i++) {
            Edge previous = path.get(i - 1);
            Edge current = path.get(i);
            int dx = Math.abs(current.getX() - previous.getX());
            int dy = Math.abs(current.getY() - previous.getY());

            assertEquals(1, Math.max(dx, dy), "Шаг должен вести в соседнюю клетку");
            assertTrue(current.getX() >= 0 && current.getX() < 27);
            assertTrue(current.getY() >= 0 && current.getY() < 21);

            if (i < path.size() - 1) {
                checkFreeCell(current, units);
            }
        }
    }

    private void checkFreeCell(Edge cell, List<Unit> units) {
        for (Unit unit : units) {
            if (unit.isAlive()) {
                assertFalse(cell.getX() == unit.getxCoordinate()
                        && cell.getY() == unit.getyCoordinate(), "Путь проходит через живого юнита");
            }
        }
    }

    @Test
    void sameCell() {
        Unit start = createUnit(3, 4);

        checkPath(start, start, List.of(start), 1);
    }

    @Test
    void nearby() {
        Unit start = createUnit(5, 4);
        Unit target = createUnit(6, 4);

        checkPath(start, target, List.of(start, target), 2);
    }

    @Test
    void straightPath() {
        Unit start = createUnit(1, 2);
        Unit target = createUnit(1, 0);

        checkPath(start, target, List.of(), 3);
    }

    @Test
    void diagonalPath() {
        Unit start = createUnit(2, 2);
        Unit target = createUnit(5, 5);

        checkPath(start, target, List.of(start, target), 4);
    }

    @Test
    void fieldCorners() {
        Unit start = createUnit(26, 20);
        Unit target = createUnit(0, 0);

        checkPath(start, target, List.of(start, target), 27);
    }

    @Test
    void obstacle() {
        Unit start = createUnit(2, 2);
        Unit target = createUnit(4, 4);
        Unit blocker = createUnit(3, 3);

        checkPath(start, target, List.of(start, target, blocker), 4);
    }

    @Test
    void deadUnit() {
        Unit start = createUnit(2, 2);
        Unit target = createUnit(4, 4);
        Unit blocker = createUnit(3, 3);
        blocker.setAlive(false);

        checkPath(start, target, List.of(start, target, blocker), 3);
    }

    @Test
    void wallWithGap() {
        Unit start = createUnit(1, 1);
        Unit target = createUnit(5, 1);
        List<Unit> units = new ArrayList<>(List.of(start, target));

        for (int y = 0; y < 21; y++) {
            if (y != 4) {
                units.add(createUnit(3, y));
            }
        }

        checkPath(start, target, units, 7);
    }

    @Test
    void blockedStart() {
        Unit start = createUnit(0, 0);
        Unit target = createUnit(3, 3);
        List<Unit> units = List.of(start, target,
                createUnit(0, 1), createUnit(1, 0), createUnit(1, 1));

        checkPath(start, target, units, 0);
    }

    @Test
    void closedWall() {
        Unit start = createUnit(1, 1);
        Unit target = createUnit(5, 1);
        List<Unit> units = new ArrayList<>(List.of(start, target));

        for (int y = 0; y < 21; y++) {
            units.add(createUnit(3, y));
        }

        checkPath(start, target, units, 0);
    }
}
