package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Класс отвечает за пошаговую симуляцию битвы между армиями.
 * Юниты действуют по убыванию силы атаки.
 */
public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Логирование действий

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        int round = 1;

        // Собираем все живые юниты один раз
        List<Unit> playerUnits = playerArmy.getUnits().stream().filter(Unit::isAlive).toList();
        List<Unit> computerUnits = computerArmy.getUnits().stream().filter(Unit::isAlive).toList();

        if (playerUnits.isEmpty() || computerUnits.isEmpty()) return;

        while (!playerUnits.isEmpty() && !computerUnits.isEmpty()) {

            // Все юниты одного раунда
            List<Unit> allUnitsThisRound = new ArrayList<>(playerUnits.size() + computerUnits.size());
            allUnitsThisRound.addAll(playerUnits);
            allUnitsThisRound.addAll(computerUnits);

            // Сортировка один раз по силе атаки
            allUnitsThisRound.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            // Каждый юнит совершает ход один раз
            for (Unit unit : allUnitsThisRound) {
                if (!unit.isAlive()) continue;
                Unit target = unit.getProgram().attack();
                if (target != null) printBattleLog.printBattleLog(unit, target);
            }

            // Обновляем списки живых юнитов один раз
            playerUnits = playerArmy.getUnits().stream().filter(Unit::isAlive).toList();
            computerUnits = computerArmy.getUnits().stream().filter(Unit::isAlive).toList();

            printRoundSummary(round++, playerUnits.size(), computerUnits.size());
        }

        printBattleResult(playerUnits.size(), computerUnits.size());
    }


    /**
     * Выполняет атаку юнита и логирует действие
     */
    private Unit performUnitAttack(Unit attacker) throws InterruptedException {
        Unit target = attacker.getProgram().attack(); // Получаем цель
        if (target != null) printBattleLog.printBattleLog(attacker, target);
        return target;
    }

    /**
     * Выводит краткий отчет по раунду
     */
    private void printRoundSummary(int round, int playerCount, int computerCount) {
        System.out.println("Round " + round + " is over!");
        System.out.println("Player army: " + playerCount + " units");
        System.out.println("Computer army: " + computerCount + " units");
        System.out.println();
    }

    /**
     * Печатает результат битвы
     */
    private void printBattleResult(int playerCount, int computerCount) {
        System.out.println("Battle is over!");
        if (playerCount == 0 && computerCount == 0) System.out.println("Draw!");
        else if (playerCount > 0) System.out.println("Player wins!");
        else System.out.println("Computer wins!");
    }
}
