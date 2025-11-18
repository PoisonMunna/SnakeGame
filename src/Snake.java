import java.awt.Point;
import java.util.LinkedList;

public class Snake {
    private LinkedList<Point> body;
    private Direction direction;
    private boolean growing;
    
    public Snake(int startX, int startY) {
        body = new LinkedList<>();
        body.add(new Point(startX, startY));
        direction = Direction.RIGHT;
        growing = false;
    }
    
    public void move() {
        Point head = body.getFirst();
        Point newHead = getNextHead(head);
        
        body.addFirst(newHead);
        
        if (!growing) {
            body.removeLast();
        } else {
            growing = false;
        }
    }
    
    private Point getNextHead(Point current) {
        int x = current.x;
        int y = current.y;
        
        switch (direction) {
            case UP:    y--; break;
            case DOWN:  y++; break;
            case LEFT:  x--; break;
            case RIGHT: x++; break;
        }
        
        return new Point(x, y);
    }
    
    public void grow() {
        growing = true;
    }
    
    public void setDirection(Direction newDirection) {
        if (direction == Direction.UP && newDirection == Direction.DOWN) return;
        if (direction == Direction.DOWN && newDirection == Direction.UP) return;
        if (direction == Direction.LEFT && newDirection == Direction.RIGHT) return;
        if (direction == Direction.RIGHT && newDirection == Direction.LEFT) return;
        
        this.direction = newDirection;
    }
    
    public Point getHead() {
        return body.getFirst();
    }
    
    public LinkedList<Point> getBody() {
        return body;
    }
    
    public boolean checkSelfCollision() {
        Point head = body.getFirst();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }
    
    public int getLength() {
        return body.size();
    }
}