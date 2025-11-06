package com.example.othello.ai;

import com.example.othello.model.Board;
import java.util.List;

public class MinimaxAI {
    private final int aiPlayer;
    private final int maxDepth;

    public MinimaxAI(int aiPlayer, int maxDepth) {
        this.aiPlayer = aiPlayer;
        this.maxDepth = maxDepth;
    }

    public int[] getBestMove(Board board) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int[] move : board.getValidMoves(aiPlayer)) {
            Board copy = board.cloneBoard();
            copy.makeMove(move[0], move[1], aiPlayer);
            int score = minimax(copy, maxDepth - 1, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
            if (score > bestScore || (score == bestScore && Math.random() > 0.5)) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimax(Board board, int depth, boolean maximizing, int alpha, int beta) {
        int currentPlayer = maximizing ? aiPlayer : 1 - aiPlayer;
        List<int[]> moves = board.getValidMoves(currentPlayer);

        if (depth == 0) {
            return Heuristic.evaluate(board, aiPlayer);
        }

        if (moves.isEmpty()) {
            // Pass turn nếu không có nước đi
            return minimax(board, depth - 1, !maximizing, alpha, beta);
        }

        if (maximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (int[] move : moves) {
                Board copy = board.cloneBoard();
                copy.makeMove(move[0], move[1], currentPlayer);
                int eval = minimax(copy, depth - 1, false, alpha, beta);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int[] move : moves) {
                Board copy = board.cloneBoard();
                copy.makeMove(move[0], move[1], currentPlayer);
                int eval = minimax(copy, depth - 1, true, alpha, beta);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }
}
