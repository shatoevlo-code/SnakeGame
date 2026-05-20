package com.example.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.paint.Color;
import java.util.Random;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class SnakeGame extends Application {

    private List<int[]> snake = new ArrayList<>();
    private int snakeX, snakeY;
    private int dx, dy;
    private int foodX, foodY;
    private int score;
    private boolean gameOver = false;

    private Timeline gameLoop;

    private final int CELL_SIZE = 20;
    private final int GRID_SIZE = 30;
    private final int WIDTH = CELL_SIZE * GRID_SIZE;
    private final int HEIGHT = CELL_SIZE * GRID_SIZE;


    private boolean gameStarted = false;

    private boolean bigFoodVisible = false; 
    private int bigFoodX, bigFoodY;

    private int bigFoodTimer = 0;

    private Random random = new Random();
    private final String SAVE_FILE = "highscore.txt";

    private int highScore = 0;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        stage.setTitle("Snake Game");
        stage.setScene(scene);
        stage.show();

        initGame();
        loadHighScore();
        update(gc);

        // Игровой цикл
        gameLoop = new Timeline(new KeyFrame(Duration.millis(150), e -> update(gc)));
        gameLoop.setCycleCount(Timeline.INDEFINITE);
       // gameLoop.play();

        // Управление
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case W -> { if (dy == 0) { dx = 0; dy = -1; } }
                case S -> { if (dy == 0) { dx = 0; dy = 1; } }
                case A -> { if (dx == 0) { dx = -1; dy = 0; } }
                case D -> { if (dx == 0) { dx = 1; dy = 0; } }
                case SPACE -> {
                    if (!gameStarted) {
                        gameStarted = true;
                        gameLoop.play();
                    }
                    if (gameOver) initGame();
                }
         //      case SPACE -> { if (gameOver) initGame(); } // перезапуск
            }
        });
    }

    private void initGame() {
        snake.clear();
        snakeX = 10;
        snakeY = 10;
        dx = 1;
        dy = 0;
        foodX = 15;
        foodY = 15;

        
        
        score = 0;
        gameOver = false;
        gameStarted = false;

        bigFoodVisible = false; 
        snake.add(new int[]{snakeX, snakeY});
    }

    private void update(GraphicsContext gc) {
        // Сначала очищаем поле
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // Рисуем сетку
 /*        gc.setStroke(Color.GRAY);
        for (int i = 0; i <= GRID_SIZE; i++) {
            // вертикальные линии
            gc.strokeLine(i * CELL_SIZE, 0, i * CELL_SIZE, HEIGHT);
            // горизонтальные линии
            gc.strokeLine(0, i * CELL_SIZE, WIDTH, i * CELL_SIZE);
        }*/

        // Рамка поля
        gc.setStroke(Color.DARKGREEN);
        gc.setLineWidth(2);
        gc.strokeRect(0, 0, WIDTH, HEIGHT);

        if (!gameStarted) {
            gc.setFill(Color.WHITE);
            gc.fillText("PRESS SPACE TO START", WIDTH / 2 - 80, HEIGHT / 2);
            return;
        }

        if (gameOver) {
            gc.setFill(Color.WHITE);
            gc.fillText("GAME OVER! Final Score: " + score, WIDTH/2 - 70, HEIGHT/2 - 20);
            gc.fillText(
                "Final Score: " + score,
                WIDTH / 2 - 80,
                HEIGHT / 2 + 10
            );
            gc.fillText(
                "Best Score: " + highScore,
                WIDTH / 2 - 80,
                HEIGHT / 2 + 40
            );

            gc.fillText("Press SPACE to Restart", WIDTH/2 - 70, HEIGHT/2 + 30);
            return;
        }

        // Движение змейки
        snakeX += dx;
        snakeY += dy;

        // Добавляем голову
        snake.add(0, new int[]{snakeX, snakeY});

        

        // Проверка выхода за границы
         if (snakeX < 0 || snakeY < 0 || snakeX >= GRID_SIZE || snakeY >= GRID_SIZE) {
           
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }
            gameOver = true;
            return;
        }

        // Проверка столкновения с собой
        for (int i = 1; i < snake.size(); i++) {
            int[] part = snake.get(i);
            if (part[0] == snakeX && part[1] == snakeY) {

                if (score > highScore) {
                    highScore = score;
                    saveHighScore();
    }
                gameOver = true;
                return;
            }
        }

        boolean ateFood = false;

        // Съедание еды
        if (snakeX == foodX && snakeY == foodY) {
           
            score++;
            ateFood = true;

             foodX = random.nextInt(GRID_SIZE);
             foodY = random.nextInt(GRID_SIZE);

            if (score % 5 == 0) {

                bigFoodVisible = true;

                bigFoodX = random.nextInt(GRID_SIZE - 1);
                bigFoodY = random.nextInt(GRID_SIZE - 1);

                bigFoodTimer = 75;
            } 
            
        }

        if (!ateFood) {
            snake.remove(snake.size() - 1);
        }

        if (bigFoodVisible &&
            snakeX >= bigFoodX &&
            snakeX < bigFoodX + 2 &&
            snakeY >= bigFoodY &&
            snakeY < bigFoodY + 2) {
                int bonus = random.nextInt(6) + 5;

                score += bonus;

                ateFood = true;

                bigFoodVisible = false;
            }
        // Отрисовка змейки
        gc.setFill(Color.LIME);
        for (int[] part : snake) {
            gc.fillRect(part[0] * CELL_SIZE, part[1] * CELL_SIZE, CELL_SIZE - 2, CELL_SIZE - 2);
        }
        if (bigFoodVisible) {

            bigFoodTimer--;

            if (bigFoodTimer <= 0) {
                bigFoodVisible = false;
            }
        }
        // Отрисовка еды
        gc.setFill(Color.ORANGERED);
        gc.fillRect(foodX * CELL_SIZE, foodY * CELL_SIZE, CELL_SIZE - 2, CELL_SIZE - 2);

        if (bigFoodVisible) {

            gc.setFill(Color.GOLD);

            gc.fillOval(
                bigFoodX * CELL_SIZE,
                bigFoodY * CELL_SIZE,
                CELL_SIZE * 2,
                CELL_SIZE * 2
            );
        }
        
        // Отображаем счёт
        gc.setFill(Color.WHITE);
        gc.fillText("Score: " + score, 10, 20);
        gc.fillText("Best: " + highScore, 10, 45);
    }


    private void loadHighScore() {

        try {
            File file = new File(SAVE_FILE);

            if (file.exists()) {

                Scanner scanner = new Scanner(file);

                if (scanner.hasNextInt()) {
                    highScore = scanner.nextInt();
                }
                scanner.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void saveHighScore() {
        try {
            FileWriter writer = new FileWriter(SAVE_FILE);

            writer.write(String.valueOf(highScore));

            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}