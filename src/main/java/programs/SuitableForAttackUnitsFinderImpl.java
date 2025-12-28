package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс определяет юнитов, которые могут атаковать в текущем раунде,
 * учитывая направление атаки и наличие врагов спереди.
 */
public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> battlefieldRows, boolean isPlayerUnit) {
        List<Unit> suitableUnits = new ArrayList<>();
        int direction = isPlayerUnit ? -1 : 1;
        int rows = battlefieldRows.size();
        int cols = battlefieldRows.get(0).size();

        // Создаем массив колонок, в которых есть враги для каждой строки
        boolean[][] hasEnemyInColumn = new boolean[rows][cols];

        for (int row = 0; row < rows; row++) {
            List<Unit> rowUnits = battlefieldRows.get(row);
            for (Unit unit : rowUnits) {
                if (!unit.isAlive()) continue;
                int targetRow = row + direction;
                if (targetRow >= 0 && targetRow < rows) {
                    hasEnemyInColumn[targetRow][unit.getyCoordinate()] = true;
                }
            }
        }

        // Выбираем юнитов, которые могут атаковать
        for (int row = 0; row < rows; row++) {
            List<Unit> rowUnits = battlefieldRows.get(row);
            for (Unit unit : rowUnits) {
                if (!unit.isAlive()) continue;
                int targetRow = row + direction;
                if (targetRow < 0 || targetRow >= rows || !hasEnemyInColumn[row][unit.getyCoordinate()]) {
                    suitableUnits.add(unit);
                }
            }
        }

        return suitableUnits;
    }

}
