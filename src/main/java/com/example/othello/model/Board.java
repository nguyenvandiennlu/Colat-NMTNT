package com.example.othello.model;
import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int SIZE = 8;
    public static final int EMPTY = -1;
    public static final int BLACK = 0;
    public static final int WHITE = 1;

    private int[][] grid;

    public Board() {
        this(true);
    }

    public Board(boolean init) {
        grid = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                grid[i][j] = EMPTY;

        if (init) {
            grid[3][3] = WHITE; grid[4][4] = WHITE;
            grid[3][4] = BLACK; grid[4][3] = BLACK;
        }
    }

    public int[][] getGrid() { return grid; }

    public boolean isValidMove(int x, int y, int player) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE || grid[x][y] != EMPTY)
            return false;

        int opponent = 1 - player;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int i = x + dx, j = y + dy, count = 0;
                while (i >= 0 && j >= 0 && i < SIZE && j < SIZE && grid[i][j] == opponent) {
                    i += dx; j += dy; count++;
                }
                if (count > 0 && i >= 0 && j >= 0 && i < SIZE && j < SIZE && grid[i][j] == player)
                    return true;
            }
        }
        return false;
    }

    public List<int[]> getValidMoves(int player) {
        List<int[]> moves = new ArrayList<>();
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                if (isValidMove(i, j, player))
                    moves.add(new int[]{i, j});
        return moves;
    }

    public void makeMove(int x, int y, int player) {
        if (!isValidMove(x, y, player)) return;
        grid[x][y] = player;
        int opponent = 1 - player;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int i = x + dx, j = y + dy;
                List<int[]> flipList = new ArrayList<>();
                while (i >= 0 && j >= 0 && i < SIZE && j < SIZE && grid[i][j] == opponent) {
                    flipList.add(new int[]{i, j});
                    i += dx; j += dy;
                }
                if (i >= 0 && j >= 0 && i < SIZE && j < SIZE && grid[i][j] == player)
                    for (int[] p : flipList)
                        grid[p[0]][p[1]] = player;
            }
        }
    }

    public Board cloneBoard() {
        Board b = new Board(false);
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                b.grid[i][j] = this.grid[i][j];
        return b;
    }

    public int countPieces() {
        int count = 0;
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                if (grid[i][j] != EMPTY) count++;
        return count;
    }
}
