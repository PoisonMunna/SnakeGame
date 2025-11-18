import java.util.*;
import java.io.*;

public class ScoreManager {
    private int currentScore;
    private PriorityQueue<Integer> highScores;
    private static final int MAX_HIGH_SCORES = 10;
    private static final String SCORE_FILE = "highscores.txt";
    
    public ScoreManager() {
        currentScore = 0;
        highScores = new PriorityQueue<>(Collections.reverseOrder());
        loadHighScores();
    }
    
    public void addScore(int points) {
        currentScore += points;
    }
    
    public void resetScore() {
        currentScore = 0;
    }
    
    public int getCurrentScore() {
        return currentScore;
    }
    
    public void saveHighScore() {
        highScores.offer(currentScore);
        
        while (highScores.size() > MAX_HIGH_SCORES) {
            highScores.poll();
        }
        
        saveHighScoresToFile();
    }
    
    public List<Integer> getHighScores() {
        List<Integer> scores = new ArrayList<>(highScores);
        scores.sort(Collections.reverseOrder());
        return scores;
    }
    
    private void loadHighScores() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SCORE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                highScores.offer(Integer.parseInt(line.trim()));
            }
        } catch (IOException e) {
            System.out.println("No previous high scores found.");
        }
    }
    
    private void saveHighScoresToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCORE_FILE))) {
            for (Integer score : highScores) {
                writer.println(score);
            }
        } catch (IOException e) {
            System.err.println("Error saving high scores: " + e.getMessage());
        }
    }
    
    public boolean isHighScore() {
        if (highScores.size() < MAX_HIGH_SCORES) {
            return true;
        }
        List<Integer> scores = new ArrayList<>(highScores);
        return currentScore > Collections.min(scores);
    }
}