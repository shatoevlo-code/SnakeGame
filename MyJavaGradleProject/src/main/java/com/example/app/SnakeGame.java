package com.example.app;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.util.*;

public class SnakeGame extends Application {

    private enum State {
        MENU,
        LEVELS,
        PLAYING,
        GAME_OVER
    }

    private enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }

    private State state = State.MENU;
    private Difficulty difficulty = Difficulty.EASY;

    private static final int WINDOW = 800;
    private static final int CELL = 20;
    private static final int SIZE = WINDOW / CELL;

    private Canvas canvas;
    private GraphicsContext g;

    private Timeline gameLoop;

    private final Random random = new Random();

    private final List<int[]> snake = new ArrayList<>();
    private static final int TOP_BAR = 40;
    private int headX;
    private int headY;

    private int dx = 1;
    private int dy = 0;

    private int score = 0;

    private int appleX;
    private int appleY;

    private boolean pearVisible = false;
    private int pearX;
    private int pearY;

    private long pearSpawnTime;

    private int speed = 150;

    private final int[][] easyMap = new int[SIZE][SIZE];
    private final int[][] mediumMap = new int[SIZE][SIZE];
    private final int[][] hardMap = new int[SIZE][SIZE];

    private int[][] currentMap;

    private Image appleImage;
    private Image pearImage;

    private int easyRecord = 0;
    private int mediumRecord = 0;
    private int hardRecord = 0;
    private int globalRecord = 0;

    private static final String RECORD_FILE = "records.dat";

    private Button playButton;
    private Button levelsButton;
    private Button backButton;

    private Button easyButton;
    private Button mediumButton;
    private Button hardButton;

    private Button restartButton;
    private Button menuButton;

        private static class Button {

        double x;
        double y;
        double w;
        double h;

        String text;

        Button(double x, double y, double w, double h, String text) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.text = text;
        }

        boolean contains(double mx, double my) {
            return mx >= x &&
                    mx <= x + w &&
                    my >= y &&
                    my <= y + h;
        }

        void draw(GraphicsContext g) {

            g.setFill(Color.web("#2e7d32"));
            g.fillRoundRect(x, y, w, h, 20, 20);

            g.setStroke(Color.WHITE);
            g.strokeRoundRect(x, y, w, h, 20, 20);

            g.setFill(Color.WHITE);
            g.fillText(text, x + 20, y + 28);
        }
    }

    private void initMaps() {

    currentMap = easyMap;

    for (int i = 5; i < 35; i++) {
        mediumMap[i][12] = 1;
        mediumMap[i][27] = 1;
    }

   for (int i = 5; i < 35; i++) {
    hardMap[i][8] = 1;
}

for (int i = 5; i < 30; i++) {
    hardMap[5][i] = 1;
}

for (int i = 10; i < 35; i++) {
    hardMap[i][20] = 1;
}

for (int i = 5; i < 30; i++) {
    hardMap[35][i] = 1;
}

for (int i = 5; i < 35; i++) {
    hardMap[i][32] = 1;
}
}

private void loadImages() {

    appleImage =
            new Image(
                    Objects.requireNonNull(
                            getClass()
                                    .getResourceAsStream(
                                            "/images/apple.png"
                                    )
                    )
            );

    pearImage =
            new Image(
                    Objects.requireNonNull(
                            getClass()
                                    .getResourceAsStream(
                                            "/images/pear.png"
                                    )
                    )
            );
}

@Override
public void start(Stage stage) {
    

    canvas = new Canvas(WINDOW, WINDOW);
    g = canvas.getGraphicsContext2D();

    Scene scene = new Scene(new StackPane(canvas));

    loadImages();
    loadRecords();

    initMaps();
    initButtons();

    resetGame();

    scene.setOnKeyPressed(e -> {

        KeyCode code = e.getCode();

        if (state != State.PLAYING)
            return;

        switch (code) {

            case W, UP -> {
                if (dy == 0) {
                    dx = 0;
                    dy = -1;
                }
            }

            case S, DOWN -> {
                if (dy == 0) {
                    dx = 0;
                    dy = 1;
                }
            }

            case A, LEFT -> {
                if (dx == 0) {
                    dx = -1;
                    dy = 0;
                }
            }

            case D, RIGHT -> {
                if (dx == 0) {
                    dx = 1;
                    dy = 0;
                }
            }

            case ESCAPE -> state = State.MENU;
        }
    });

      scene.setOnMouseMoved(e -> handleMouseMove(e.getX(), e.getY()));

    scene.setOnMouseClicked(e ->
            handleClick(e.getX(), e.getY()));

    startLoop();

    stage.setTitle("Snake Deluxe");

    stage.setScene(scene);

    stage.setWidth(800);
    stage.setHeight(800);

    stage.setResizable(false);

    stage.centerOnScreen();

    stage.getIcons().add(
        new Image(
                Objects.requireNonNull(
                        getClass().getResourceAsStream(
                                "/snake-icon.png"
                        )
                )
        )
);

    stage.show();

    canvas.requestFocus();
}

private void startLoop() {

    if (gameLoop != null) {
        gameLoop.stop();
    }

    gameLoop = new Timeline(
            new KeyFrame(
                    Duration.millis(speed),
                    e -> update()
            )
    );

    gameLoop.setCycleCount(
            Timeline.INDEFINITE
    );

    gameLoop.play();
}


private void handleMouseMove(double mx,
                             double my) {

    if (state != State.PLAYING)
        return;

    double centerX =
            headX * CELL + CELL / 2.0;

    double centerY =
            headY * CELL + CELL / 2.0;

    double diffX = mx - centerX;
    double diffY = my - centerY;

    if (Math.abs(diffX)
            > Math.abs(diffY)) {

        if (diffX > 0 && dx != -1) {

            dx = 1;
            dy = 0;

        } else if (diffX < 0
                && dx != 1) {

            dx = -1;
            dy = 0;
        }

    } else {

        if (diffY > 0
                && dy != -1) {

            dx = 0;
            dy = 1;

        } else if (diffY < 0
                && dy != 1) {

            dx = 0;
            dy = -1;
        }
    }
}

private void initButtons() {

    playButton =
            new Button(
                    300,
                    250,
                    200,
                    60,
                    "PLAY"
            );

    levelsButton =
            new Button(
                    300,
                    340,
                    200,
                    60,
                    "LEVELS"
            );

    backButton =
            new Button(
                    20,
                    20,
                    120,
                    40,
                    "BACK"
            );

    easyButton =
            new Button(
                    280,
                    220,
                    240,
                    60,
                    "EASY"
            );

    mediumButton =
            new Button(
                    280,
                    320,
                    240,
                    60,
                    "MEDIUM"
            );

    hardButton =
            new Button(
                    280,
                    420,
                    240,
                    60,
                    "HARD"
            );

    restartButton =
            new Button(
                    280,
                    350,
                    240,
                    60,
                    "RESTART"
            );

    menuButton =
            new Button(
                    280,
                    450,
                    240,
                    60,
                    "MENU"
            );
}

private void handleClick(double x,
                         double y) {
    System.out.println("CLICK: " + x + " " + y);
    System.out.println("STATE: " + state);
    if (state == State.MENU) {

        if (playButton.contains(x, y)) {

            resetGame();

            state =
                    State.PLAYING;
        }

        if (levelsButton.contains(x, y)) {

            state =
                    State.LEVELS;
        }
    }

    else if (state == State.LEVELS) {

        if (easyButton.contains(x, y)) {

    difficulty = Difficulty.EASY;
    currentMap = easyMap;
    speed = 150;

    resetGame();
    startLoop();

    state = State.PLAYING;
}

        if (mediumButton.contains(x, y)) {

    difficulty = Difficulty.MEDIUM;
    currentMap = mediumMap;
    speed = 100;

    resetGame();
    startLoop();

    state = State.PLAYING;
}

        if (hardButton.contains(x, y)) {

    difficulty = Difficulty.HARD;
    currentMap = hardMap;
    speed = 70;

    resetGame();
    startLoop();

    state = State.PLAYING;
}

        if (backButton.contains(x, y)) {

            state =
                    State.MENU;
        }
    }

    else if (state == State.GAME_OVER) {

        if (restartButton.contains(x, y)) {

            resetGame();

            state =
                    State.PLAYING;
        }

        if (menuButton.contains(x, y)) {

            state =
                    State.MENU;
        }
    }
}

private void resetGame() {

    snake.clear();

    headX = 10;
    headY = 10;

    dx = 1;
    dy = 0;

    score = 0;

    pearVisible = false;

    snake.add(
            new int[]{
                    headX,
                    headY
            }
    );

    spawnApple();
}

private void update() {

    g.setFill(Color.web("#101010"));
    g.fillRect(0, 0, WINDOW, WINDOW);

    switch (state) {

        case MENU -> {
            drawMenu();
            return;
        }

        case LEVELS -> {
            drawLevels();
            return;
        }

        case GAME_OVER -> {
            drawGameOver();
            return;
        }
    }

    moveSnake();

    drawMap();

    drawApple();

    if (pearVisible) {
        drawPear();
    }

    drawSnake();

    drawHUD();
}

private void moveSnake() {

    int nextX = headX + dx;
    int nextY = headY + dy;

    if (collision(nextX, nextY)) {

        updateRecords();

        state = State.GAME_OVER;

        return;
    }

    headX = nextX;
    headY = nextY;

    snake.add(
            0,
            new int[]{
                    headX,
                    headY
            }
    );

    boolean grow = false;

    if (headX == appleX &&
            headY == appleY) {

        score++;

        grow = true;

        spawnApple();

        if (score > 0 &&
                score % 5 == 0 &&
                !pearVisible) {

            spawnPear();
        }
    }

    if (pearVisible &&
            headX == pearX &&
            headY == pearY) {

        int bonus =
                random.nextInt(6) + 5;

        score += bonus;

        pearVisible = false;

        grow = true;
    }

    if (!grow) {

        snake.remove(
                snake.size() - 1
        );
    }

    if (pearVisible) {

        long elapsed =
                System.currentTimeMillis()
                        - pearSpawnTime;

        if (elapsed >= 10000) {

            pearVisible = false;
        }
    }
}

private boolean collision(
        int x,
        int y) {

    if (x < 0 ||
            y < 0 ||
            x >= SIZE ||
            y >= SIZE) {

        return true;
    }

    if (currentMap[x][y] == 1) {

        return true;
    }

    for (int i = 0;
         i < snake.size();
         i++) {

        int[] p = snake.get(i);

        if (p[0] == x &&
                p[1] == y) {

            return true;
        }
    }

    return false;
}

private void spawnApple() {

    while (true) {

        int x =
                random.nextInt(SIZE);

        int y =
                random.nextInt(SIZE);

        if (currentMap[x][y] == 1)
            continue;

        appleX = x;
        appleY = y;

        return;
    }
}

private void spawnPear() {

    while (true) {

        int x =
                random.nextInt(SIZE);

        int y =
                random.nextInt(SIZE);

        if (currentMap[x][y] == 1)
            continue;

        pearX = x;
        pearY = y;

        pearVisible = true;

        pearSpawnTime =
                System.currentTimeMillis();

        return;
    }
}

private void updateRecords() {

    switch (difficulty) {

        case EASY -> {

            if (score > easyRecord) {

                easyRecord =
                        score;
            }
        }

        case MEDIUM -> {

            if (score > mediumRecord) {

                mediumRecord =
                        score;
            }
        }

        case HARD -> {

            if (score > hardRecord) {

                hardRecord =
                        score;
            }
        }
    }

    if (score > globalRecord) {

        globalRecord =
                score;
    }

    saveRecords();
}

private void drawHUD() {

    g.setFill(Color.WHITE);

    g.setFont(
            Font.font(22)
    );

    g.fillText(
            "Score: " + score,
            15,
            30
    );

    g.fillText(
            "Best: " + globalRecord,
            650,
            30
    );

    if (pearVisible) {

        long left =
                10 -
                ((System.currentTimeMillis()
                        - pearSpawnTime)
                        / 1000);

        g.setFill(
                Color.GOLD
        );

        g.fillText(
                "PEAR: " + left,
                330,
                30
        );
    }
}

private void drawMap() {

    g.setFill(Color.web("#37474F"));

    for (int x = 0; x < SIZE; x++) {

        for (int y = 0; y < SIZE; y++) {

            if (currentMap[x][y] == 1) {

                g.fillRoundRect(
                        x * CELL,
                        y * CELL,
                        CELL,
                        CELL,
                        8,
                        8
                );
            }
        }
    }
}

private void drawApple() {

    g.drawImage(
            appleImage,
            appleX * CELL,
            appleY * CELL,
            CELL,
            CELL
    );
}

private void drawPear() {

    g.drawImage(
            pearImage,
            pearX * CELL,
            pearY * CELL,
            CELL,
            CELL
    );
}

private void drawSnake() {

    for (int i = snake.size() - 1; i >= 0; i--) {

        int[] part = snake.get(i);

        if (i == 0) {

            g.setFill(
                    Color.web("#1B5E20")
            );

        } else {

            double shade =
                    0.8 -
                    Math.min(
                            i * 0.015,
                            0.35
                    );

            g.setFill(
                    Color.color(
                            0.2,
                            shade,
                            0.2
                    )
            );
        }

        g.fillRoundRect(
                part[0] * CELL + 1,
                part[1] * CELL + 1,
                CELL - 2,
                CELL - 2,
                10,
                10
        );
    }

    drawEyes();
}

private void drawEyes() {

    double x =
            headX * CELL;

    double y =
            headY * CELL;

    g.setFill(Color.WHITE);

    if (dx == 1) {

        g.fillOval(x + 12, y + 4, 4, 4);
        g.fillOval(x + 12, y + 12, 4, 4);

    } else if (dx == -1) {

        g.fillOval(x + 4, y + 4, 4, 4);
        g.fillOval(x + 4, y + 12, 4, 4);

    } else if (dy == -1) {

        g.fillOval(x + 4, y + 4, 4, 4);
        g.fillOval(x + 12, y + 4, 4, 4);

    } else {

        g.fillOval(x + 4, y + 12, 4, 4);
        g.fillOval(x + 12, y + 12, 4, 4);
    }

    g.setFill(Color.BLACK);

    if (dx == 1) {

        g.fillOval(x + 13, y + 5, 2, 2);
        g.fillOval(x + 13, y + 13, 2, 2);

    } else if (dx == -1) {

        g.fillOval(x + 5, y + 5, 2, 2);
        g.fillOval(x + 5, y + 13, 2, 2);

    } else if (dy == -1) {

        g.fillOval(x + 5, y + 5, 2, 2);
        g.fillOval(x + 13, y + 5, 2, 2);

    } else {

        g.fillOval(x + 5, y + 13, 2, 2);
        g.fillOval(x + 13, y + 13, 2, 2);
    }
}

private void drawMenu() {

    g.setFill(
            Color.web("#0D1117")
    );

    g.fillRect(
            0,
            0,
            WINDOW,
            WINDOW
    );

    g.setFill(Color.WHITE);

    g.setFont(
            Font.font(48)
    );

    g.fillText(
            "SNAKE DELUXE",
            220,
            180
    );

    g.setFont(
            Font.font(22)
    );

    g.fillText(
            "Global Record: " + globalRecord,
            280,
            230
    );

    playButton.draw(g);
    levelsButton.draw(g);
}

private void drawLevels() {

    g.setFill(
            Color.web("#121212")
    );

    g.fillRect(
            0,
            0,
            WINDOW,
            WINDOW
    );

    g.setFill(Color.WHITE);

    g.setFont(
            Font.font(40)
    );

    g.fillText(
            "SELECT LEVEL",
            240,
            150
    );

    g.setFont(
            Font.font(20)
    );

    g.fillText(
            "Easy Best: " + easyRecord,
            300,
            190
    );

    g.fillText(
            "Medium Best: " + mediumRecord,
            300,
            210
    );

    g.fillText(
            "Hard Best: " + hardRecord,
            300,
            230
    );

    easyButton.draw(g);
    mediumButton.draw(g);
    hardButton.draw(g);

    backButton.draw(g);
}

private void drawGameOver() {

    g.setFill(
            Color.web("#111111")
    );

    g.fillRect(
            0,
            0,
            WINDOW,
            WINDOW
    );

    g.setFill(Color.RED);

    g.setFont(
            Font.font(48)
    );

    g.fillText(
            "GAME OVER",
            250,
            220
    );

    g.setFill(Color.WHITE);

    g.setFont(
            Font.font(28)
    );

    g.fillText(
            "Score: " + score,
            330,
            280
    );

    restartButton.draw(g);
    menuButton.draw(g);
}

public static void main(String[] args) {
    launch(args);
}
private void saveRecords() {

    try (PrintWriter out =
                 new PrintWriter(
                         new FileWriter(RECORD_FILE))) {

        out.println(easyRecord);
        out.println(mediumRecord);
        out.println(hardRecord);
        out.println(globalRecord);

    } catch (Exception ignored) {
    }
}

private void loadRecords() {

    File file = new File(RECORD_FILE);

    if (!file.exists()) {
        return;
    }

    try (Scanner sc = new Scanner(file)) {

        easyRecord = sc.nextInt();
        mediumRecord = sc.nextInt();
        hardRecord = sc.nextInt();
        globalRecord = sc.nextInt();

    } catch (Exception ignored) {
    }
}}

