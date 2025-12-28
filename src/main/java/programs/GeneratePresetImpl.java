package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Класс отвечает за генерацию армии с учетом бюджета,
 * ограничений на количество юнитов одного типа и размеров поля.
 */
public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11; // Максимальное количество юнитов одного типа
    private static final int BOARD_WIDTH = 21;        // Ширина поля
    private static final int BOARD_HEIGHT = 3;        // Высота поля

    @Override
    public Army generate(List<Unit> availableUnits, int budget) {
        Army army = new Army();
        List<Unit> placedUnits = new ArrayList<>();
        Map<String, Integer> unitTypeCount = new HashMap<>();
        Random random = new Random();

        // Сортируем юнитов по эффективности: сначала атака/стоимость, потом здоровье/стоимость
        List<Unit> sortedUnits = availableUnits.stream()
                .sorted(this::compareUnitEfficiency)
                .collect(Collectors.toList());

        while (!sortedUnits.isEmpty() && budget > 0) {
            Unit template = sortedUnits.get(0);
            String unitType = template.getUnitType();
            int cost = template.getCost();
            int currentCount = unitTypeCount.getOrDefault(unitType, 0);

            // Если достигнут лимит или юнит слишком дорогой, убираем его из списка
            if (currentCount >= MAX_UNITS_PER_TYPE || budget < cost) {
                sortedUnits.remove(0);
                continue;
            }

            // Ищем доступные координаты для нового юнита
            Optional<Coordinates> coordinates = findAvailableCoordinates(placedUnits, random);
            if (coordinates.isPresent()) {
                currentCount++;
                unitTypeCount.put(unitType, currentCount);

                // Создаем новый юнит с уникальным именем и координатами
                String uniqueName = unitType + " " + currentCount;
                Unit newUnit = createUnitWithCoordinates(template, uniqueName,
                        coordinates.get().x(), coordinates.get().y());

                placedUnits.add(newUnit);
                army.getUnits().add(newUnit);
                budget -= cost; // Уменьшаем оставшийся бюджет
            } else {
                // Если свободных координат нет, убираем юнит из списка
                sortedUnits.remove(0);
            }
        }

        return army;
    }

    /**
     * Находит случайные доступные координаты на поле, учитывая занятые клетки.
     */
    private Optional<Coordinates> findAvailableCoordinates(List<Unit> placedUnits, Random random) {
        List<Coordinates> allCoordinates = new ArrayList<>();
        for (int y = 0; y < BOARD_HEIGHT; y++) {
            for (int x = 0; x < BOARD_WIDTH; x++) {
                boolean occupied = placedUnits.stream()
                        .anyMatch(u -> u.getxCoordinate() == x && u.getyCoordinate() == y);
                if (!occupied) allCoordinates.add(new Coordinates(x, y));
            }
        }
        if (allCoordinates.isEmpty()) return Optional.empty();
        return Optional.of(allCoordinates.get(random.nextInt(allCoordinates.size())));
    }

    /**
     * Сравнивает юнитов по эффективности (атака/стоимость, затем здоровье/стоимость)
     */
    private int compareUnitEfficiency(Unit u1, Unit u2) {
        double eff1 = (double) u1.getBaseAttack() / u1.getCost();
        double eff2 = (double) u2.getBaseAttack() / u2.getCost();
        if (Double.compare(eff2, eff1) != 0) return Double.compare(eff2, eff1);

        double dur1 = (double) u1.getHealth() / u1.getCost();
        double dur2 = (double) u2.getHealth() / u2.getCost();
        return Double.compare(dur2, dur1);
    }

    /**
     * Создает новый юнит на основе шаблона с заданными именем и координатами
     */
    private Unit createUnitWithCoordinates(Unit template, String name, int x, int y) {
        return new Unit(
                name,
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                template.getAttackBonuses(),
                template.getDefenceBonuses(),
                x,
                y
        );
    }

    // Класс для хранения координат
    private record Coordinates(int x, int y) {}
}
