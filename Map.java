package GameSnake;

import java.util.Random;

public class Map {
    private int x;
    private int y;
    public Map(int x, int y){
        this.x = x;
        this.y = y;
    }
    public boolean isOutBoundary(SnakePosition position){
        return position.getX() < 0 || position.getX() >= x
                || position.getY() < 0 || position.getY() >= y;
    }
    public SnakePosition getRandomPosition(){
        Random random = new Random();
        int a = random.nextInt(x);
        int b = random.nextInt(y);
        return new SnakePosition(a, b);
    }

}
