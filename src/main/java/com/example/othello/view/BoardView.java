package com.example.othello.view;

import com.example.othello.ai.MinimaxAI;
import com.example.othello.model.Board;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.util.List;
import java.util.Optional;

public class BoardView {
    private GridPane root;
    private VBox container;
    private HBox scoreBox;
    private Label blackScoreLabel;
    private Label whiteScoreLabel;

    private Board board;
    private MinimaxAI ai;
    private int currentPlayer = Board.BLACK;

    public BoardView(Board board, MinimaxAI ai) {
        this.board = board;
        this.ai = ai;

        root = new GridPane();
        root.setPadding(new Insets(10));
        root.setHgap(2);
        root.setVgap(2);

        // Khung hiển thị điểm
        scoreBox = new HBox(20);
        scoreBox.setPadding(new Insets(10));
        blackScoreLabel = new Label("⚫: 2");
        whiteScoreLabel = new Label("⚪: 2");
        blackScoreLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: black;");
        whiteScoreLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: black;");
        scoreBox.getChildren().addAll(blackScoreLabel, whiteScoreLabel);

        container = new VBox(10, scoreBox, root);
        container.setPadding(new Insets(10));

        drawBoard();
        updateScore();
    }

    private void drawBoard() {
        root.getChildren().clear();

        for (int i = 0; i < Board.SIZE; i++) {
            for (int j = 0; j < Board.SIZE; j++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(60, 60);
                cell.setBackground(new Background(new BackgroundFill(Color.DARKGREEN, CornerRadii.EMPTY, Insets.EMPTY)));

                int piece = board.getGrid()[i][j];
                if (piece != Board.EMPTY) {
                    Circle c = new Circle(25);
                    c.setFill(piece == Board.BLACK ? Color.BLACK : Color.WHITE);
                    cell.getChildren().add(c);

                    // Hiệu ứng FadeTransition nhẹ khi vẽ lại
                    FadeTransition ft = new FadeTransition(Duration.millis(200), c);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();
                }

                int x = i, y = j;
                cell.setOnMouseClicked((MouseEvent e) -> handleMove(x, y));
                root.add(cell, j, i);
            }
        }

        // 🔹 Thêm dấu chấm ở các ô hợp lệ
        List<int[]> validMoves = board.getValidMoves(currentPlayer);
        for (int[] move : validMoves) {
            int i = move[0];
            int j = move[1];
            StackPane cell = getNodeFromGridPane(root, j, i);
            if (cell != null) {
                Circle dot = new Circle(5, currentPlayer == Board.BLACK ? Color.BLACK : Color.WHITE);
                dot.setOpacity(0.5);
                FadeTransition ft = new FadeTransition(Duration.millis(300), dot);
                ft.setFromValue(0);
                ft.setToValue(0.5);
                ft.play();
                cell.getChildren().add(dot);
            }
        }

        updateScore();
    }

    private void handleMove(int x, int y) {
        if (!board.isValidMove(x, y, currentPlayer)) return;
        board.makeMove(x, y, currentPlayer);
        currentPlayer = 1 - currentPlayer;
        drawBoard();

        // ---- KIỂM TRA CẢ 2 KHÔNG CÒN NƯỚC HỢP LỆ ----
        if (board.getValidMoves(currentPlayer).isEmpty()) {
            int other = 1 - currentPlayer;
            if (board.getValidMoves(other).isEmpty()) {
                showGameOver();
                return;
            } else {
                currentPlayer = other;
            }
        }

        // ---- AI move ----
        int[] aiMove = ai.getBestMove(board);
        if (aiMove != null) {
            board.makeMove(aiMove[0], aiMove[1], currentPlayer);
            currentPlayer = 1 - currentPlayer;
            drawBoard();
        }

        // ---- Kiểm tra lại sau nước đi của AI ----
        if (board.getValidMoves(currentPlayer).isEmpty()) {
            int other = 1 - currentPlayer;
            if (board.getValidMoves(other).isEmpty()) {
                showGameOver();
            } else {
                currentPlayer = other;
                drawBoard();
            }
        }
    }

    private void showGameOver() {
        int blackCount = 0, whiteCount = 0;
        for (int[] row : board.getGrid()) {
            for (int cell : row) {
                if (cell == Board.BLACK) blackCount++;
                else if (cell == Board.WHITE) whiteCount++;
            }
        }

        String winner;
        String emoji;
        Color color;
        if (blackCount > whiteCount) {
            winner = "Người chơi (Đen) thắng!";
            emoji = "🎉";
            color = Color.BLACK;
        } else if (whiteCount > blackCount) {
            winner = "Máy (Trắng) thắng!";
            emoji = "🤖";
            color = Color.DARKBLUE;
        } else {
            winner = "Hòa nhau!";
            emoji = "🤝";
            color = Color.GRAY;
        }

        // Dùng AlertType.NONE và 2 ButtonType tùy chỉnh
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.NONE);
        alert.setTitle("🎯 Trò chơi kết thúc");

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #f4f4f4; -fx-alignment: center;");

        Label title = new Label(emoji + " " + winner);
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + toRgbString(color) + ";");

        Label score = new Label("⚫ Điểm Đen: " + blackCount + "    ⚪ Điểm Trắng: " + whiteCount);
        score.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333;");

        box.getChildren().addAll(title, score);
        box.setAlignment(javafx.geometry.Pos.CENTER);

        alert.getDialogPane().setContent(box);
        alert.getDialogPane().setMinWidth(320);

        ButtonType playAgain = new ButtonType("Chơi lại");
        ButtonType exit = new ButtonType("Thoát");
        alert.getButtonTypes().setAll(playAgain, exit);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == playAgain) {
            // Reset lại bàn cờ và trạng thái
            this.board = new Board();          // tạo bàn mới
            this.currentPlayer = Board.BLACK;  // đặt người chơi đen đi trước (hoặc tuỳ bạn)
            drawBoard();
            updateScore();
        } else {
            // Đóng ứng dụng
            Platform.exit();
        }
    }
    private void updateScore() {
        int blackCount = 0, whiteCount = 0;
        int[][] grid = board.getGrid();
        for (int i = 0; i < Board.SIZE; i++) {
            for (int j = 0; j < Board.SIZE; j++) {
                if (grid[i][j] == Board.BLACK) blackCount++;
                else if (grid[i][j] == Board.WHITE) whiteCount++;
            }
        }
        blackScoreLabel.setText("⚫: " + blackCount);
        whiteScoreLabel.setText("⚪: " + whiteCount);
    }

    private StackPane getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                return (StackPane) node;
            }
        }
        return null;
    }

    private String toRgbString(Color c) {
        return String.format("rgb(%d,%d,%d)",
                (int) (c.getRed() * 255),
                (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255));
    }

    public VBox getRoot() {
        return container;
    }
}
