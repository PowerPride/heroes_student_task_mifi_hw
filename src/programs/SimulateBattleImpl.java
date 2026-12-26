package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        Set<Unit> player = prepareArmy(playerArmy);
        Set<Unit> computer = prepareArmy(computerArmy);
        long health = totalHealth(player) + totalHealth(computer);

        while (!player.isEmpty() && !computer.isEmpty()) {
            playRound(player, computer);

            long remainingHealth = totalHealth(player) + totalHealth(computer);
            if (remainingHealth == health) {
                break;
            }
            health = remainingHealth;
        }
    }

    private Set<Unit> prepareArmy(Army army) {
        List<Unit> units = new ArrayList<>(army.getUnits());
        units.removeIf(unit -> !unit.isAlive());
        units.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return new LinkedHashSet<>(units);
    }

    private void playRound(Set<Unit> player, Set<Unit> computer) throws InterruptedException {
        Queue<Unit> playerTurns = new ArrayDeque<>(player);
        Queue<Unit> computerTurns = new ArrayDeque<>(computer);
        boolean playerTurn = playerTurns.element().getBaseAttack()
                >= computerTurns.element().getBaseAttack();

        while (!playerTurns.isEmpty() || !computerTurns.isEmpty()) {
            if (player.isEmpty() || computer.isEmpty()) {
                return;
            }

            if (computerTurns.isEmpty() || (playerTurn && !playerTurns.isEmpty())) {
                takeTurn(playerTurns, player, computer);
                playerTurn = false;
            } else {
                takeTurn(computerTurns, computer, player);
                playerTurn = true;
            }
        }
    }

    private void takeTurn(Queue<Unit> turns, Set<Unit> allies, Set<Unit> enemies)
            throws InterruptedException {
        while (!turns.isEmpty()) {
            Unit attacker = turns.remove();
            if (!attacker.isAlive()) {
                continue;
            }

            Unit target = attacker.getProgram().attack();
            if (printBattleLog != null) {
                printBattleLog.printBattleLog(attacker, target);
            }

            if (!attacker.isAlive()) {
                allies.remove(attacker);
            }
            if (target != null && !target.isAlive()) {
                enemies.remove(target);
            }
            return;
        }
    }

    private long totalHealth(Set<Unit> units) {
        long health = 0;
        for (Unit unit : units) {
            health += unit.getHealth();
        }
        return health;
    }
}
