// ============================================
// File: GameBoard.java
// Complete version with all imports
// ============================================

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameBoard extends JPanel implements ActionListener {
    private static final int GRID_WIDTH = 30;
    private static final int GRID_HEIGHT = 30;
    private static final int CELL_SIZE = 20;
    private static final int DELAY = 100;  // milliseconds
    
    private Snake snake;
    private Food currentFood;
    private GameState gameState;
    private ScoreManager scoreManager;
    private Timer timer;
    private Random random;
    
    // Obstacles - ArrayList to store obstacle positions
    private List<Point> obstacles;
    
    public GameBoard() {
        setPreferredSize(new Dimension(GRID_WIDTH * CELL_SIZE, GRID_HEIGHT * CELL_SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);
        
        // Initialize all objects
        snake = new Snake(GRID_WIDTH / 2, GRID_HEIGHT / 2);
        scoreManager = new ScoreManager();
        random = new Random();
        obstacles = new ArrayList<>();  // Initialize obstacle list
        
        generateFood();
        generateObstacles();
        
        gameState = GameState.PLAYING;
        
        timer = new Timer(DELAY, this);
        timer.start();
        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e.getKeyCode());
            }
        });
    }
    
    private void generateFood() {
        int foodType = random.nextInt(10);
        
        if (foodType < 7) {
            currentFood = new RegularFood(GRID_WIDTH, GRID_HEIGHT);
        } else if (foodType < 9) {
            currentFood = new BonusFood(GRID_WIDTH, GRID_HEIGHT);
        } else {
            currentFood = new SpecialFood(GRID_WIDTH, GRID_HEIGHT);
        }
        
        // Make sure food doesn't spawn on snake or obstacles
        while (snake.getBody().contains(currentFood.getPosition()) ||
               obstacles.contains(currentFood.getPosition())) {
            currentFood = new RegularFood(GRID_WIDTH, GRID_HEIGHT);
        }
    }
    
    private void generateObstacles() {
        obstacles.clear();
        int numObstacles = 5;  // Number of obstacles to generate
        
        for (int i = 0; i < numObstacles; i++) {
            Point obstacle;
            do {
                int x = random.nextInt(GRID_WIDTH);
                int y = random.nextInt(GRID_HEIGHT);
                obstacle = new Point(x, y);
            } while (snake.getBody().contains(obstacle) || 
                     obstacles.contains(obstacle) ||
                     isNearSnakeStart(obstacle));
            
            obstacles.add(obstacle);
        }
    }
    
    // Helper method to avoid obstacles near snake start position
    private boolean isNearSnakeStart(Point p) {
        Point start = new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2);
        int distance = Math.abs(p.x - start.x) + Math.abs(p.y - start.y);
        return distance < 3;  // Keep 3 cells away from start
    }
    
    private void handleKeyPress(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                snake.setDirection(Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                snake.setDirection(Direction.DOWN);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                snake.setDirection(Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                snake.setDirection(Direction.RIGHT);
                break;
            case KeyEvent.VK_SPACE:
                if (gameState == GameState.PLAYING) {
                    gameState = GameState.PAUSED;
                    timer.stop();
                } else if (gameState == GameState.PAUSED) {
                    gameState = GameState.PLAYING;
                    timer.start();
                }
                break;
            case KeyEvent.VK_R:
                if (gameState == GameState.GAME_OVER) {
                    restartGame();
                }
                break;
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == GameState.PLAYING) {
            snake.move();
            checkCollisions();
            repaint();
        }
    }
    
    private void checkCollisions() {
        Point head = snake.getHead();
        
        // Check wall collision
        if (head.x < 0 || head.x >= GRID_WIDTH || 
            head.y < 0 || head.y >= GRID_HEIGHT) {
            gameOver();
            return;
        }
        
        // Check self collision
        if (snake.checkSelfCollision()) {
            gameOver();
            return;
        }
        
        // Check obstacle collision
        if (obstacles.contains(head)) {
            gameOver();
            return;
        }
        
        // Check food collision
        if (head.equals(currentFood.getPosition())) {
            snake.grow();
            scoreManager.addScore(currentFood.getPoints());
            generateFood();
            
            // Increase difficulty every 5 foods
            if (scoreManager.getCurrentScore() % 50 == 0) {
                increaseDifficulty();
            }
        }
    }
    
    private void increaseDifficulty() {
        int currentDelay = timer.getDelay();
        if (currentDelay > 50) {
            timer.setDelay(currentDelay - 10);
        }
        // Add more obstacles as game progresses
        if (obstacles.size() < 15) {
            addRandomObstacle();
        }
    }
    
    private void addRandomObstacle() {
        Point obstacle;
        int attempts = 0;
        do {
            int x = random.nextInt(GRID_WIDTH);
            int y = random.nextInt(GRID_HEIGHT);
            obstacle = new Point(x, y);
            attempts++;
            if (attempts > 50) return; // Prevent infinite loop
        } while (snake.getBody().contains(obstacle) || 
                 obstacles.contains(obstacle) ||
                 currentFood.getPosition().equals(obstacle));
        
        obstacles.add(obstacle);
    }
    
    private void gameOver() {
        gameState = GameState.GAME_OVER;
        timer.stop();
        scoreManager.saveHighScore();
    }
    
    private void restartGame() {
        snake = new Snake(GRID_WIDTH / 2, GRID_HEIGHT / 2);
        scoreManager.resetScore();
        generateFood();
        generateObstacles();
        gameState = GameState.PLAYING;
        timer.setDelay(DELAY);
        timer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (gameState == GameState.PLAYING || gameState == GameState.PAUSED) {
            drawGame(g);
        } else if (gameState == GameState.GAME_OVER) {
            drawGameOver(g);
        }
    }
    
    private void drawGame(Graphics g) {
        // Draw grid (optional, for visual reference)
        g.setColor(new Color(30, 30, 30));
        for (int i = 0; i <= GRID_WIDTH; i++) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRID_HEIGHT * CELL_SIZE);
        }
        for (int i = 0; i <= GRID_HEIGHT; i++) {
            g.drawLine(0, i * CELL_SIZE, GRID_WIDTH * CELL_SIZE, i * CELL_SIZE);
        }
        
        // Draw snake
        for (int i = 0; i < snake.getBody().size(); i++) {
            Point p = snake.getBody().get(i);
            if (i == 0) {
                // Head - brighter green
                g.setColor(Color.GREEN);
                g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                // Draw eyes
                g.setColor(Color.WHITE);
                int eyeSize = CELL_SIZE / 4;
                g.fillOval(p.x * CELL_SIZE + 3, p.y * CELL_SIZE + 3, eyeSize, eyeSize);
                g.fillOval(p.x * CELL_SIZE + CELL_SIZE - 3 - eyeSize, 
                          p.y * CELL_SIZE + 3, eyeSize, eyeSize);
            } else {
                // Body - darker green with gradient
                int greenValue = Math.max(100, 200 - i * 5);
                g.setColor(new Color(0, greenValue, 0));
                g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
            // Border
            g.setColor(Color.BLACK);
            g.drawRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
        
        // Draw food
        g.setColor(currentFood.getColor());
        Point foodPos = currentFood.getPosition();
        g.fillOval(foodPos.x * CELL_SIZE, foodPos.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        
        // Add shine effect to food
        g.setColor(Color.WHITE);
        g.fillOval(foodPos.x * CELL_SIZE + 2, foodPos.y * CELL_SIZE + 2, 
                   CELL_SIZE / 3, CELL_SIZE / 3);
        
        // Draw obstacles
        g.setColor(Color.GRAY);
        for (Point obstacle : obstacles) {
            g.fillRect(obstacle.x * CELL_SIZE, obstacle.y * CELL_SIZE, 
                      CELL_SIZE, CELL_SIZE);
            // Add 3D effect
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(obstacle.x * CELL_SIZE, obstacle.y * CELL_SIZE,
                      obstacle.x * CELL_SIZE + CELL_SIZE, obstacle.y * CELL_SIZE);
            g.drawLine(obstacle.x * CELL_SIZE, obstacle.y * CELL_SIZE,
                      obstacle.x * CELL_SIZE, obstacle.y * CELL_SIZE + CELL_SIZE);
            g.setColor(Color.DARK_GRAY);
            g.drawLine(obstacle.x * CELL_SIZE + CELL_SIZE, obstacle.y * CELL_SIZE,
                      obstacle.x * CELL_SIZE + CELL_SIZE, 
                      obstacle.y * CELL_SIZE + CELL_SIZE);
            g.drawLine(obstacle.x * CELL_SIZE, obstacle.y * CELL_SIZE + CELL_SIZE,
                      obstacle.x * CELL_SIZE + CELL_SIZE, 
                      obstacle.y * CELL_SIZE + CELL_SIZE);
            g.setColor(Color.GRAY);
        }
        
        // Draw HUD (Heads-Up Display)
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + scoreManager.getCurrentScore(), 10, 20);
        g.drawString("Length: " + snake.getLength(), 10, 40);
        g.drawString("Obstacles: " + obstacles.size(), 10, 60);
        
        // Draw pause message
        if (gameState == GameState.PAUSED) {
            // Semi-transparent overlay
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, GRID_WIDTH * CELL_SIZE, GRID_HEIGHT * CELL_SIZE);
            
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            String pauseText = "PAUSED";
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(pauseText);
            g.drawString(pauseText, 
                        (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                        GRID_HEIGHT * CELL_SIZE / 2);
            
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            String resumeText = "Press SPACE to resume";
            textWidth = g.getFontMetrics().stringWidth(resumeText);
            g.setColor(Color.WHITE);
            g.drawString(resumeText, 
                        (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                        GRID_HEIGHT * CELL_SIZE / 2 + 40);
        }
    }
    
    private void drawGameOver(Graphics g) {
        // Dark overlay
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, GRID_WIDTH * CELL_SIZE, GRID_HEIGHT * CELL_SIZE);
        
        // Game Over text
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        String gameOverText = "GAME OVER";
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(gameOverText);
        g.drawString(gameOverText, 
                    (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                    GRID_HEIGHT * CELL_SIZE / 2 - 100);
        
        // Score info
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        String scoreText = "Final Score: " + scoreManager.getCurrentScore();
        textWidth = g.getFontMetrics().stringWidth(scoreText);
        g.drawString(scoreText, 
                    (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                    GRID_HEIGHT * CELL_SIZE / 2 - 40);
        
        String lengthText = "Snake Length: " + snake.getLength();
        textWidth = g.getFontMetrics().stringWidth(lengthText);
        g.drawString(lengthText, 
                    (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                    GRID_HEIGHT * CELL_SIZE / 2 - 10);
        
        // High score indicator
        if (scoreManager.isHighScore()) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            String highScoreText = "★ NEW HIGH SCORE! ★";
            textWidth = g.getFontMetrics().stringWidth(highScoreText);
            g.drawString(highScoreText, 
                        (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                        GRID_HEIGHT * CELL_SIZE / 2 + 30);
        }
        
        // Restart instruction
        g.setColor(Color.GREEN);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String restartText = "Press R to Restart";
        textWidth = g.getFontMetrics().stringWidth(restartText);
        g.drawString(restartText, 
                    (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                    GRID_HEIGHT * CELL_SIZE / 2 + 70);
        
        // Draw high scores table
        g.setColor(Color.CYAN);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        String leaderboardTitle = "HIGH SCORES";
        textWidth = g.getFontMetrics().stringWidth(leaderboardTitle);
        g.drawString(leaderboardTitle, 
                    (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                    GRID_HEIGHT * CELL_SIZE / 2 + 120);
        
        List<Integer> highScores = scoreManager.getHighScores();
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        for (int i = 0; i < Math.min(5, highScores.size()); i++) {
            g.setColor(i == 0 ? Color.YELLOW : Color.WHITE);
            String scoreEntry = (i + 1) + ". " + highScores.get(i);
            textWidth = g.getFontMetrics().stringWidth(scoreEntry);
            g.drawString(scoreEntry, 
                        (GRID_WIDTH * CELL_SIZE - textWidth) / 2, 
                        GRID_HEIGHT * CELL_SIZE / 2 + 150 + i * 25);
        }
    }
}