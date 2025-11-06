package com.example.othello;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.example.othello.model.Board;
import com.example.othello.ai.MinimaxAI;
import com.example.othello.view.BoardView;


public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Board board = new Board();
        MinimaxAI ai = new MinimaxAI(1, 5); // White, depth=5
        BoardView view = new BoardView(board, ai);
        Scene scene = new Scene(view.getRoot());
        stage.setTitle("Othello AI (JavaFX + Minimax)");
        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args) {
        launch(args);
    }
}