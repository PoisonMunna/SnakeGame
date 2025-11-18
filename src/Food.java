import java.awt.Color;
import java.awt.Point;
import java.util.Random;

public abstract class Food {
    protected Point position;
    protected int points;
    protected Color color;
    
    public Food(int gridWidth, int gridHeight) {
        generatePosition(gridWidth, gridHeight);
    }
    
    protected void generatePosition(int gridWidth, int gridHeight) {
        Random rand = new Random();
        int x = rand.nextInt(gridWidth);
        int y = rand.nextInt(gridHeight);
        position = new Point(x, y);
    }
    
    public abstract int getPoints();
    public abstract Color getColor();
    
    public Point getPosition() {
        return position;
    }
}

class RegularFood extends Food {
    public RegularFood(int gridWidth, int gridHeight) {
        super(gridWidth, gridHeight);
        this.points = 10;
        this.color = Color.RED;
    }
    
    @Override
    public int getPoints() {
        return points;
    }
    
    @Override
    public Color getColor() {
        return color;
    }
}

class SpecialFood extends Food {
    public SpecialFood(int gridWidth, int gridHeight) {
        super(gridWidth, gridHeight);
        this.points = 50;
        this.color = Color.YELLOW;
    }
    
    @Override
    public int getPoints() {
        return points;
    }
    
    @Override
    public Color getColor() {
        return color;
    }
}

class BonusFood extends Food {
    public BonusFood(int gridWidth, int gridHeight) {
        super(gridWidth, gridHeight);
        this.points = 25;
        this.color = Color.CYAN;
    }
    
    @Override
    public int getPoints() {
        return points;
    }
    
    @Override
    public Color getColor() {
        return color;
    }
}