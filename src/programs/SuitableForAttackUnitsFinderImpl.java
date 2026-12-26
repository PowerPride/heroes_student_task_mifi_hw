package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        boolean[][] occupied = new boolean[WIDTH][HEIGHT];
        List<Unit> targets = new ArrayList<>();
        int direction = isLeftArmyTarget ? 1 : -1;

        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (unit.isAlive()) {
                    occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                }
            }
        }

        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (!unit.isAlive()) {
                    continue;
                }

                int neighbourX = unit.getxCoordinate() + direction;
                int y = unit.getyCoordinate();

                if (neighbourX < 0 || neighbourX >= WIDTH || !occupied[neighbourX][y]) {
                    targets.add(unit);
                }
            }
        }

        return targets;
    }
}


