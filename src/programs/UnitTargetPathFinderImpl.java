package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            { -1, -1 }, { -1, 0 }, { -1, 1 },
            {  0, -1 },            {  0, 1 },
            {  1, -1 }, {  1, 0 }, {  1, 1 }
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (!isWithinField(startX, startY) || !isWithinField(targetX, targetY)) {
            return new ArrayList<>();
        }

        boolean[][] occupiedCells = createOccupiedCells(attackUnit, targetUnit, existingUnitList);
        boolean[][] visitedCells = new boolean[WIDTH][HEIGHT];
        Edge[][] previousCells = new Edge[WIDTH][HEIGHT];

        Queue<Edge> cellsQueue = new ArrayDeque<>();

        cellsQueue.add(new Edge(startX, startY));
        visitedCells[startX][startY] = true;

        while (!cellsQueue.isEmpty()) {
            Edge currentCell = cellsQueue.poll();

            if (currentCell.getX() == targetX && currentCell.getY() == targetY) {
                return restorePath(currentCell, previousCells);
            }

            for (int[] direction : DIRECTIONS) {
                int nextX = currentCell.getX() + direction[0];
                int nextY = currentCell.getY() + direction[1];

                if (!isWithinField(nextX, nextY) || occupiedCells[nextX][nextY] || visitedCells[nextX][nextY]) {
                    continue;
                }

                visitedCells[nextX][nextY] = true;
                previousCells[nextX][nextY] = currentCell;

                cellsQueue.add(new Edge(nextX, nextY));
            }
        }

        return new ArrayList<>();
    }

    private boolean[][] createOccupiedCells(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        boolean[][] occupiedCells = new boolean[WIDTH][HEIGHT];

        for (Unit unit : existingUnitList) {
            if (unit == attackUnit || unit == targetUnit || !unit.isAlive()) {
                continue;
            }

            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();

            if (isWithinField(x, y)) {
                occupiedCells[x][y] = true;
            }
        }

        return occupiedCells;
    }

    private boolean isWithinField(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private List<Edge> restorePath(Edge targetCell, Edge[][] previousCells) {
        List<Edge> path = new ArrayList<>();
        Edge currentCell = targetCell;

        while (currentCell != null) {
            path.add(currentCell);

            currentCell = previousCells[currentCell.getX()][currentCell.getY()];
        }

        Collections.reverse(path);

        return path;
    }
}
