package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;
    private static final int HEIGHT = 21;
    private static final int FRONT_X = 2;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(type -> type.getCost() <= 0 || type.getCost() > maxPoints);
        types.sort(this::compareUnits);

        int[] counts = chooseUnits(types, maxPoints);
        int spent = 0;

        for (int i = 0; i < types.size(); i++) {
            Unit type = types.get(i);
            for (int number = 1; number <= counts[i]; number++) {
                army.getUnits().add(createUnit(type, number));
            }
            spent += counts[i] * type.getCost();
        }

        army.setPoints(spent);
        placeUnits(army.getUnits());
        return army;
    }

    private int[] chooseUnits(List<Unit> types, int maxPoints) {
        int[] counts = new int[types.size()];
        int remaining = maxPoints;
        boolean allAtLimit = true;

        for (int i = 0; i < types.size(); i++) {
            int cost = types.get(i).getCost();
            counts[i] = Math.min(MAX_PER_TYPE, remaining / cost);
            remaining -= counts[i] * cost;

            if (counts[i] < MAX_PER_TYPE) {
                allAtLimit = false;
            }
        }

        if (remaining == 0 || allAtLimit) {
            return counts;
        }

        boolean[][] possible = findPossibleCosts(types, maxPoints);
        remaining = maxPoints;
        while (!possible[0][remaining]) {
            remaining--;
        }

        for (int i = 0; i < types.size(); i++) {
            int cost = types.get(i).getCost();
            int count = Math.min(MAX_PER_TYPE, remaining / cost);

            while (!possible[i + 1][remaining - count * cost]) {
                count--;
            }

            counts[i] = count;
            remaining -= count * cost;
        }
        return counts;
    }

    private boolean[][] findPossibleCosts(List<Unit> types, int maxPoints) {
        int size = types.size();
        boolean[][] possible = new boolean[size + 1][maxPoints + 1];
        possible[size][0] = true;

        for (int i = size - 1; i >= 0; i--) {
            int cost = types.get(i).getCost();

            for (int points = 0; points <= maxPoints; points++) {
                if (!possible[i + 1][points]) {
                    continue;
                }

                int limit = Math.min(MAX_PER_TYPE, (maxPoints - points) / cost);
                for (int count = 0; count <= limit; count++) {
                    possible[i][points + count * cost] = true;
                }
            }
        }
        return possible;
    }

    private int compareUnits(Unit first, Unit second) {
        long firstAttack = (long) first.getBaseAttack() * second.getCost();
        long secondAttack = (long) second.getBaseAttack() * first.getCost();

        if (firstAttack != secondAttack) {
            return Long.compare(secondAttack, firstAttack);
        }

        long firstHealth = (long) first.getHealth() * second.getCost();
        long secondHealth = (long) second.getHealth() * first.getCost();
        return Long.compare(secondHealth, firstHealth);
    }

    private Unit createUnit(Unit type, int number) {
        String name = type.getUnitType() + " " + number;
        return new Unit(name, type.getUnitType(), type.getHealth(),
                type.getBaseAttack(), type.getCost(), type.getAttackType(),
                copyBonuses(type.getAttackBonuses()), copyBonuses(type.getDefenceBonuses()),
                0, 0);
    }

    private Map<String, Double> copyBonuses(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }

    private void placeUnits(List<Unit> units) {
        for (int i = 0; i < units.size(); i++) {
            Unit unit = units.get(i);
            unit.setxCoordinate(FRONT_X - i / HEIGHT);
            unit.setyCoordinate(i % HEIGHT);
        }
    }
}
