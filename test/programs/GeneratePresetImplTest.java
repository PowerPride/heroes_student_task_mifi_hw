package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {

    private final GeneratePresetImpl generator = new GeneratePresetImpl();
    private final Unit archer = createUnit("Archer", 10, 2, 20);
    private final Unit knight = createUnit("Knight", 30, 5, 50);

    private Unit createUnit(String type, int health, int attack, int cost) {
        String attackType = type.equals("Archer") ? "Ranged combat" : "Close combat";
        return new Unit(type, type, health, attack, cost, attackType,
                new HashMap<>(), new HashMap<>(), 0, 0);
    }

    private Army generate(List<Unit> types, int maxPoints) {
        Army army = generator.generate(types, maxPoints);
        assertNotNull(army, "generate() вернул null");

        int spent = 0;
        for (Unit unit : army.getUnits()) {
            spent += unit.getCost();
        }
        assertEquals(spent, army.getPoints());
        assertTrue(spent <= maxPoints);

        for (Unit type : types) {
            assertTrue(countUnits(army, type.getUnitType()) <= 11);
        }
        return army;
    }

    private int countUnits(Army army, String type) {
        int count = 0;
        for (Unit unit : army.getUnits()) {
            if (unit.getUnitType().equals(type)) {
                count++;
            }
        }
        return count;
    }

    @Test
    void emptyList() {
        Army army = generate(List.of(), 1500);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void zeroPoints() {
        Army army = generate(List.of(archer), 0);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void notEnoughPoints() {
        Army army = generate(List.of(archer), 19);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void spentPoints() {
        Army army = generate(List.of(archer), 55);

        assertEquals(2, army.getUnits().size());
        assertEquals(40, army.getPoints());
    }

    @Test
    void typeLimit() {
        Army army = generate(List.of(archer, knight), 1500);

        assertEquals(11, countUnits(army, "Archer"));
        assertEquals(11, countUnits(army, "Knight"));
        assertEquals(22, army.getUnits().size());
        assertEquals(770, army.getPoints());
    }

    @Test
    void attackPerPoint() {
        Unit strongArcher = createUnit("Archer", 10, 3, 20);

        Army army = generate(List.of(knight, strongArcher), 100);

        assertEquals(5, countUnits(army, "Archer"));
        assertEquals(0, countUnits(army, "Knight"));
        assertEquals(100, army.getPoints());
    }

    @Test
    void healthPerPoint() {
        Unit pikeman = createUnit("Pikeman", 15, 3, 30);
        Unit toughArcher = createUnit("Archer", 12, 2, 20);

        Army army = generate(List.of(pikeman, toughArcher), 60);

        assertEquals(3, countUnits(army, "Archer"));
        assertEquals(0, countUnits(army, "Pikeman"));
        assertEquals(60, army.getPoints());
    }

    @Test
    void remainingPoints() {
        Army army = generate(List.of(archer, knight), 70);

        assertEquals(1, countUnits(army, "Knight"));
        assertEquals(1, countUnits(army, "Archer"));
        assertEquals(70, army.getPoints());
    }

    @Test
    void threeArchersInsteadOfKnight() {
        Army army = generate(List.of(knight, archer), 60);

        assertEquals(60, army.getPoints());
        assertEquals(3, countUnits(army, "Archer"));
        assertEquals(0, countUnits(army, "Knight"));
    }

    @Test
    void knightAndThreeArchers() {
        Army army = generate(List.of(knight, archer), 110);

        assertEquals(110, army.getPoints());
        assertEquals(1, countUnits(army, "Knight"));
        assertEquals(3, countUnits(army, "Archer"));
    }

    @Test
    void smallestPossibleRemainder() {
        Unit swordsman = createUnit("Swordsman", 20, 4, 40);

        Army army = generate(List.of(knight, swordsman), 85);

        assertEquals(80, army.getPoints());
        assertEquals(2, countUnits(army, "Swordsman"));
        assertEquals(0, countUnits(army, "Knight"));
    }

    @Test
    void separateUnits() {
        Army army = generate(List.of(archer), 40);

        assertEquals(2, army.getUnits().size());
        Unit first = army.getUnits().get(0);
        Unit second = army.getUnits().get(1);

        assertNotSame(archer, first);
        assertNotSame(archer, second);
        assertNotSame(first, second);
        assertNotEquals(first.getName(), second.getName());
        assertTrue(first.getName().matches("Archer [0-9]+"));
        assertTrue(second.getName().matches("Archer [0-9]+"));
    }

    @Test
    void fullArmy() {
        Unit swordsman = createUnit("Swordsman", 20, 4, 40);
        Unit pikeman = createUnit("Pikeman", 15, 3, 30);
        List<Unit> types = List.of(knight, swordsman, pikeman, archer);

        Army army = generate(types, 1500);

        assertEquals(1500, army.getPoints());
    }
}
