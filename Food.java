package GameSnake;

public class Food {
    private SnakePosition position;
    public Food(SnakePosition position){
        this.position = position;
    }
    public SnakePosition getPosition(){
        return position;
    }
    public void generateNewPosition(Map map, Snake snake){
        SnakePosition snakePosition;
        do{
            snakePosition = map.getRandomPosition();
        } while (snake.isCollidingWithBody(snakePosition));
        this.position = snakePosition;
    }
}
