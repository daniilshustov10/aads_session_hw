package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Map<Integer, Unit> suitableUnitsByY = new LinkedHashMap<>();

        for (List<Unit> units : unitsByRow) {
            for (Unit unit : units) {
                if (!unit.isAlive()) {
                    continue;
                }

                int y = unit.getyCoordinate();
                Unit currentUnit = suitableUnitsByY.get(y);

                if (currentUnit == null || isUnitCloserToAttackingArmy(unit, currentUnit, isLeftArmyTarget)) {
                    suitableUnitsByY.put(y, unit);
                }
            }
        }

        return new ArrayList<>(suitableUnitsByY.values());
    }

    private boolean isUnitCloserToAttackingArmy(
            Unit unit,
            Unit currentUnit,
            boolean isLeftArmyTarget) {

        if (isLeftArmyTarget) {
            return unit.getxCoordinate() > currentUnit.getxCoordinate();
        }

        return unit.getxCoordinate() < currentUnit.getxCoordinate();
    }
}
