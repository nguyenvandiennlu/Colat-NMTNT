package com.example.othello.ai;

import com.example.othello.model.Board;

public class Heuristic {
    private static final int[][] WEIGHTS = {
            {100, -20, 10, 5, 5, 10, -20, 100},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            {10, -2, -1, -1, -1, -1, -2, 10},
            {5, -2, -1, -1, -1, -1, -2, 5},
            {5, -2, -1, -1, -1, -1, -2, 5},
            {10, -2, -1, -1, -1, -1, -2, 10},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            {100, -20, 10, 5, 5, 10, -20, 100}
    };

    public static int evaluate(Board board, int player) {
        int score = 0;
        int[][] g = board.getGrid();

        for (int i = 0; i < Board.SIZE; i++) {
            for (int j = 0; j < Board.SIZE; j++) {
                if (g[i][j] == player)
                    score += WEIGHTS[i][j];
                else if (g[i][j] == 1 - player)
                    score -= WEIGHTS[i][j];
            }
        }

        // mobility bonus
        int playerMoves = board.getValidMoves(player).size();
        int opponentMoves = board.getValidMoves(1 - player).size();
        score += 5 * (playerMoves - opponentMoves);

        return score;
    }
}
