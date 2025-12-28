package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.EdgeDistance;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

/**
 * Класс реализует поиск пути от атакующего юнита до цели на поле,
 * избегая препятствий (живые юниты, кроме атакующего и цели).
 * Используется алгоритм Дейкстры.
 */
public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int INFINITY = Integer.MAX_VALUE;

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {1, 1}, {-1, 1}, {1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attacker, Unit target, List<Unit> allUnits) {
        int startX = attacker.getxCoordinate(), startY = attacker.getyCoordinate();
        int targetX = target.getxCoordinate(), targetY = target.getyCoordinate();

        boolean[][] visited = new boolean[HEIGHT][WIDTH];
        Edge[][] previous = new Edge[HEIGHT][WIDTH];

        // Создаем множество препятствий
        boolean[][] blocked = new boolean[HEIGHT][WIDTH];
        for (Unit u : allUnits) {
            if (u == attacker || u == target || !u.isAlive()) continue;
            blocked[u.getyCoordinate()][u.getxCoordinate()] = true;
        }

        PriorityQueue<EdgeDistance> openSet = new PriorityQueue<>(Comparator.comparingInt(EdgeDistance::getDistance));
        openSet.add(new EdgeDistance(startX, startY, 0));
        int[][] gScore = new int[HEIGHT][WIDTH];
        for (int[] row : gScore) Arrays.fill(row, INFINITY);
        gScore[startY][startX] = 0;

        while (!openSet.isEmpty()) {
            EdgeDistance current = openSet.poll();
            int cx = current.getX(), cy = current.getY();
            if (visited[cy][cx]) continue;
            visited[cy][cx] = true;
            if (cx == targetX && cy == targetY) break;

            for (int[] dir : DIRECTIONS) {
                int nx = cx + dir[0], ny = cy + dir[1];
                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT) continue;
                if (visited[ny][nx] || (blocked[ny][nx] && !(nx == targetX && ny == targetY))) continue;

                int tentativeG = gScore[cy][cx] + 1;
                if (tentativeG < gScore[ny][nx]) {
                    gScore[ny][nx] = tentativeG;
                    previous[ny][nx] = new Edge(cx, cy);
                    int fScore = tentativeG + Math.abs(nx - targetX) + Math.abs(ny - targetY);
                    openSet.add(new EdgeDistance(nx, ny, fScore));
                }
            }
        }

        // Восстанавливаем путь
        List<Edge> path = new ArrayList<>();
        int cx = targetX, cy = targetY;
        if (previous[cy][cx] == null) return path;
        while (!(cx == startX && cy == startY)) {
            path.add(new Edge(cx, cy));
            Edge prev = previous[cy][cx];
            cx = prev.getX(); cy = prev.getY();
        }
        path.add(new Edge(startX, startY));
        Collections.reverse(path);
        return path;
    }
}
