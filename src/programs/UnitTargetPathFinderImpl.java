package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (!isInside(startX, startY) || !isInside(targetX, targetY)) {
            return List.of();
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            if (unit.isAlive() && isInside(x, y)) {
                blocked[x][y] = true;
            }
        }
        blocked[startX][startY] = false;
        blocked[targetX][targetY] = false;

        List<Edge> path = directPath(startX, startY, targetX, targetY, blocked);
        if (!path.isEmpty()) {
            return path;
        }

        Queue<Edge> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        Edge[][] previous = new Edge[WIDTH][HEIGHT];

        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.remove();

            for (int[] direction : DIRECTIONS) {
                int x = current.getX() + direction[0];
                int y = current.getY() + direction[1];

                if (!isInside(x, y) || blocked[x][y] || visited[x][y]) {
                    continue;
                }

                visited[x][y] = true;
                previous[x][y] = current;
                Edge next = new Edge(x, y);

                if (x == targetX && y == targetY) {
                    return buildPath(next, previous);
                }

                queue.add(next);
            }
        }

        return List.of();
    }

    private List<Edge> directPath(int x, int y, int targetX, int targetY, boolean[][] blocked) {
        List<Edge> path = new ArrayList<>();
        path.add(new Edge(x, y));

        while (x != targetX || y != targetY) {
            x += Integer.compare(targetX, x);
            y += Integer.compare(targetY, y);

            if (blocked[x][y]) {
                return List.of();
            }
            path.add(new Edge(x, y));
        }

        return path;
    }

    private List<Edge> buildPath(Edge current, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }
        Collections.reverse(path);
        return path;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
