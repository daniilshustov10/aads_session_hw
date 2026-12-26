package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_UNITS_PER_TYPE = 11;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> armyUnits = new ArrayList<>();
        List<Unit> sortedUnitTypes = unitList.stream()
                .sorted(this::compareUnits)
                .toList();

        int remainingPoints = maxPoints;

        Queue<Unit> queueUnits = new ArrayDeque<>(sortedUnitTypes);

        while (!queueUnits.isEmpty() && remainingPoints > 0) {
            Unit unitTemplate = queueUnits.poll();

            int cost = unitTemplate.getCost();
            int count = Math.min(
                    MAX_UNITS_PER_TYPE,
                    remainingPoints / cost
            );

            for (int i = 0; i < count; i++) {
                Unit unit = createUnit(unitTemplate, i);

                armyUnits.add(unit);
                remainingPoints -= cost;
            }
        }

        Army army = new Army(armyUnits);
        army.setPoints(maxPoints - remainingPoints);

        return army;
    }

    private int compareUnits(Unit first, Unit second) {
        int result = Long.compare(
                (long) second.getBaseAttack() * first.getCost(),
                (long) first.getBaseAttack() * second.getCost()
        );

        if (result != 0) {
            return result;
        }

        result = Long.compare(
                (long) second.getHealth() * first.getCost(),
                (long) first.getHealth() * second.getCost()
        );

        if (result != 0) {
            return result;
        }

        return Integer.compare(first.getCost(), second.getCost());
    }

    private Unit createUnit(Unit unitTemplate, int index) {
        Position position = getPosition(unitTemplate.getUnitType(), index);

        return new Unit(
                unitTemplate.getUnitType() + " " + (index + 1),
                unitTemplate.getUnitType(),
                unitTemplate.getHealth(),
                unitTemplate.getBaseAttack(),
                unitTemplate.getCost(),
                unitTemplate.getAttackType(),
                new HashMap<>(unitTemplate.getAttackBonuses()),
                new HashMap<>(unitTemplate.getDefenceBonuses()),
                position.x(),
                position.y()
        );
    }

    private Position getPosition(String unitType, int index) {
        switch (unitType) {
            case "Archer":
                if (index == MAX_UNITS_PER_TYPE - 1) {
                    return new Position(0, 0);
                }

                return new Position(0, 2 * index + 1);

            case "Pikeman":
                if (index == MAX_UNITS_PER_TYPE - 1) {
                    return new Position(2, 1);
                }

                return new Position(1, 2 * index + 1);

            case "Swordsman":
                return new Position(1, 2 * index);

            case "Knight":
                return new Position(2, 2 * index);

            default:
                throw new IllegalArgumentException("Неизвестный тип юнита: " + unitType);
        }
    }

    private record Position(int x, int y) {}
}