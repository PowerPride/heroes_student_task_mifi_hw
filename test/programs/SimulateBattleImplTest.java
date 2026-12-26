package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {

    private final SimulateBattleImpl battle = new SimulateBattleImpl();
    private final Army player = new Army();
    private final Army computer = new Army();
    private final List<Unit> turns = new ArrayList<>();
    private final List<Unit> targets = new ArrayList<>();
    private final List<Unit> misses = new ArrayList<>();
    private int number = 1;

    @BeforeEach
    void setupLog() throws ReflectiveOperationException {
        PrintBattleLog log = (attacker, target) -> {
            turns.add(attacker);
            targets.add(target);
        };

        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, log);
    }

    private Unit addUnit(Army army, int health, int attack) {
        Unit archer = new Unit("Archer " + number++, "Archer", health, attack, 20,
                "Ranged combat", new HashMap<>(), new HashMap<>(), 0, 0);
        army.getUnits().add(archer);
        army.setPoints(army.getPoints() + archer.getCost());
        return archer;
    }

    private void aim(Unit attacker, Unit target) {
        attacker.setProgram(new Program(attacker, null, null, null) {
            @Override
            public Unit attack() {
                assertTrue(attacker.isAlive(), "Погибший юнит получил ход");
                if (target == null) {
                    assertFalse(misses.contains(attacker), "В этом бою повторного пропуска быть не должно");
                    misses.add(attacker);
                    return null;
                }

                assertTrue(target.isAlive(), "Цель уже погибла");
                target.setHealth(target.getHealth() - attacker.getBaseAttack());
                target.setAlive(target.getHealth() > 0);
                return target;
            }
        });
    }

    @Test
    void emptyArmy() throws InterruptedException {
        Unit enemy = addUnit(computer, 10, 2);
        aim(enemy, null);

        battle.simulate(player, computer);

        assertTrue(misses.isEmpty());
        assertTrue(turns.isEmpty());
        assertEquals(10, enemy.getHealth());
    }

    @Test
    void oneHit() throws InterruptedException {
        Unit hero = addUnit(player, 10, 5);
        Unit enemy = addUnit(computer, 5, 2);
        aim(hero, enemy);
        aim(enemy, hero);

        battle.simulate(player, computer);

        assertEquals(List.of(hero), turns);
        assertEquals(List.of(enemy), targets);
        assertFalse(enemy.isAlive());
        assertEquals(10, hero.getHealth());
        assertEquals(20, player.getPoints());
        assertEquals(20, computer.getPoints());
    }

    @Test
    void severalRounds() throws InterruptedException {
        Unit hero = addUnit(player, 10, 4);
        Unit enemy = addUnit(computer, 10, 2);
        GameSpeedUtil speed = new GameSpeedUtil(0);
        hero.setProgram(new UserArcherProgram(hero, player, computer, speed));
        enemy.setProgram(new ComputerArcherProgram(enemy, computer, player, speed));

        battle.simulate(player, computer);

        assertEquals(List.of(hero, enemy, hero, enemy, hero), turns);
        assertEquals(List.of(enemy, hero, enemy, hero, enemy), targets);
        assertEquals(6, hero.getHealth());
        assertFalse(enemy.isAlive());
    }

    @Test
    void attackOrder() throws InterruptedException {
        Unit weak = addUnit(player, 10, 4);
        Unit strong = addUnit(player, 10, 6);
        Unit weakEnemy = addUnit(computer, 8, 1);
        Unit strongEnemy = addUnit(computer, 12, 2);
        aim(weak, weakEnemy);
        aim(strong, strongEnemy);
        aim(weakEnemy, weak);
        aim(strongEnemy, strong);

        battle.simulate(player, computer);

        assertEquals(List.of(strong, strongEnemy, weak, weakEnemy,
                strong, weakEnemy, weak), turns);
    }

    @Test
    void deadUnit() throws InterruptedException {
        Unit dead = addUnit(player, 0, 10);
        dead.setAlive(false);
        Unit hero = addUnit(player, 10, 5);
        Unit enemy = addUnit(computer, 5, 1);
        aim(dead, enemy);
        aim(hero, enemy);
        aim(enemy, hero);

        battle.simulate(player, computer);

        assertEquals(List.of(hero), turns);
    }

    @Test
    void killedBeforeTurn() throws InterruptedException {
        Unit first = addUnit(player, 10, 6);
        Unit second = addUnit(player, 10, 4);
        Unit enemy = addUnit(computer, 6, 5);
        Unit reserve = addUnit(computer, 4, 2);
        aim(first, enemy);
        aim(second, reserve);
        aim(enemy, first);
        aim(reserve, first);

        battle.simulate(player, computer);

        assertEquals(List.of(first, reserve, second), turns);
        assertEquals(8, first.getHealth());
        assertFalse(enemy.isAlive());
        assertFalse(reserve.isAlive());
    }

    @Test
    void extraTurns() throws InterruptedException {
        Unit first = addUnit(player, 10, 5);
        Unit second = addUnit(player, 10, 4);
        Unit third = addUnit(player, 10, 3);
        Unit enemy = addUnit(computer, 12, 2);
        aim(first, enemy);
        aim(second, enemy);
        aim(third, enemy);
        aim(enemy, first);

        battle.simulate(player, computer);

        assertEquals(List.of(first, enemy, second, third), turns);
        assertFalse(enemy.isAlive());
    }

    @Test
    void computerWins() throws InterruptedException {
        Unit hero = addUnit(player, 6, 4);
        Unit first = addUnit(computer, 10, 3);
        Unit second = addUnit(computer, 10, 2);
        Unit third = addUnit(computer, 10, 1);
        aim(hero, first);
        aim(first, hero);
        aim(second, hero);
        aim(third, hero);

        battle.simulate(player, computer);

        assertEquals(List.of(hero, first, second, third), turns);
        assertFalse(hero.isAlive());
        assertEquals(6, first.getHealth());
    }

    @Test
    void noTarget() throws InterruptedException {
        Unit hero = addUnit(player, 2, 5);
        Unit enemy = addUnit(computer, 10, 2);
        aim(hero, null);
        aim(enemy, hero);

        battle.simulate(player, computer);

        assertEquals(List.of(hero, enemy), turns);
        assertNull(targets.get(0));
        assertSame(hero, targets.get(1));
        assertFalse(hero.isAlive());
    }

    @Test
    void noTargets() {
        Unit hero = addUnit(player, 10, 4);
        Unit enemy = addUnit(computer, 10, 2);
        aim(hero, null);
        aim(enemy, null);

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> battle.simulate(player, computer));

        assertEquals(List.of(hero, enemy), misses);
        assertEquals(List.of(hero, enemy), turns);
        assertNull(targets.get(0));
        assertNull(targets.get(1));
        assertTrue(hero.isAlive());
        assertTrue(enemy.isAlive());
    }

    @Test
    void bothArmiesLoseUnitsInOneRound() throws InterruptedException {
        Unit first = addUnit(player, 4, 6);
        Unit second = addUnit(player, 10, 3);
        Unit enemy = addUnit(computer, 6, 5);
        Unit reserve = addUnit(computer, 3, 4);
        aim(first, enemy);
        aim(second, reserve);
        aim(enemy, first);
        aim(reserve, first);

        battle.simulate(player, computer);

        assertEquals(List.of(first, reserve, second), turns);
        assertEquals(List.of(enemy, first, reserve), targets);
        assertFalse(first.isAlive());
        assertFalse(enemy.isAlive());
        assertFalse(reserve.isAlive());
        assertTrue(second.isAlive());
        assertEquals(10, second.getHealth());
        assertEquals(40, player.getPoints());
        assertEquals(40, computer.getPoints());
    }

    @Test
    void longBattle() {
        Unit hero = addUnit(player, 30, 1);
        Unit enemy = addUnit(computer, 30, 1);
        aim(hero, enemy);
        aim(enemy, hero);

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> battle.simulate(player, computer));

        assertEquals(59, turns.size());
        for (int i = 1; i < turns.size(); i++) {
            assertNotSame(turns.get(i - 1), turns.get(i));
        }

        Unit winner = turns.get(0);
        Unit loser = targets.get(0);
        assertTrue(winner.isAlive());
        assertEquals(1, winner.getHealth());
        assertFalse(loser.isAlive());
        assertEquals(0, loser.getHealth());
    }

    @ParameterizedTest
    @ValueSource(ints = {100, 500, 1000})
    void largeArmies(int size) {
        List<Unit> enemies = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Unit hero = addUnit(player, 10, 2);
            Unit enemy = addUnit(computer, 4, 1);
            aim(hero, enemy);
            aim(enemy, hero);
            enemies.add(enemy);
        }

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> battle.simulate(player, computer));

        assertEquals(size, player.getUnits().size());
        for (Unit hero : player.getUnits()) {
            assertTrue(hero.isAlive());
        }
        for (Unit enemy : enemies) {
            assertFalse(enemy.isAlive());
        }
    }
}
