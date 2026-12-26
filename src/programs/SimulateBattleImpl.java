package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        long alivePlayerUnitsCount = countAliveUnits(playerArmy);
        long aliveComputerUnitsCount = countAliveUnits(computerArmy);

        while (alivePlayerUnitsCount > 0 && aliveComputerUnitsCount > 0) {
            LinkedHashSet<Unit> playerUnitsQueue = createUnitsQueue(playerArmy);
            LinkedHashSet<Unit> computerUnitsQueue = createUnitsQueue(computerArmy);

            while (!playerUnitsQueue.isEmpty() || !computerUnitsQueue.isEmpty()) {
                if (!playerUnitsQueue.isEmpty()) {
                    if (performAttack(playerUnitsQueue, computerUnitsQueue)) {
                        aliveComputerUnitsCount--;
                    }

                    if (aliveComputerUnitsCount == 0) {
                        return;
                    }
                }

                if (!computerUnitsQueue.isEmpty()) {
                    if (performAttack(computerUnitsQueue, playerUnitsQueue)) {
                        alivePlayerUnitsCount--;
                    }

                    if (alivePlayerUnitsCount == 0) {
                        return;
                    }
                }
            }
        }
    }

    private long countAliveUnits(Army army) {
        return army.getUnits().stream()
                .filter(Unit::isAlive)
                .count();
    }

    private LinkedHashSet<Unit> createUnitsQueue(Army army) {
        return army.getUnits().stream()
                .filter(Unit::isAlive)
                .sorted(Comparator.comparingInt(Unit::getBaseAttack).reversed())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private boolean performAttack(
            LinkedHashSet<Unit> attackerUnitsQueue,
            LinkedHashSet<Unit> targetUnitsQueue)
            throws InterruptedException {

        Unit attackingUnit = attackerUnitsQueue.iterator().next();
        attackerUnitsQueue.remove(attackingUnit);

        Unit targetUnit = attackingUnit.getProgram().attack();

        printBattleLog.printBattleLog(attackingUnit, targetUnit);

        if (targetUnit != null && !targetUnit.isAlive()) {
            targetUnitsQueue.remove(targetUnit);
            return true;
        }

        return false;
    }
}
