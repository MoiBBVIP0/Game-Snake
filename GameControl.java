package GameSnake;

public class GameControl {
    private Snake snake;
    private Food food;
    private Map map;
    private boolean gameOver;
    private int score;

    public GameControl(int width, int height) {
        map = new Map(width, height);
        snake = new Snake(DirectionOfMovement.RIGHT);
        food = new Food(null);
        food.generateNewPosition(map, snake);
        gameOver = false;
        score = 0;
    }



    public void tick() {
  //      handleInput();
        SnakePosition newHead = snake.calculateNewHead();
        if (map.isOutBoundary(newHead)) {
            gameOver = true;
            return;
        }
        if (snake.isCollidingWithBody(newHead)) {
            gameOver = true;
            return;
        }
        if (newHead.equals(food.getPosition())) {
            snake.move(true);
            food.generateNewPosition(map, snake);
            score++;
        } else {
            snake.move(false);
        }
   //     render();
    }

    public int getScore() {
        return score;
    }
//    public void gameLoop() {
//        while (!gameOver) {
//            tick();
//            try {
//                Thread.sleep(300);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//        }
//        System.out.println("Game Over!");
//    }
//    private void handleInput() {
//        Scanner sc = new Scanner(System.in);
//        if (sc.hasNext()) {
//            String str = sc.nextLine();
//            switch (str.toLowerCase()) {
//                case "w": snake.updateDirection(DirectionOfMovement.UP);
//                break;
//                case "a": snake.updateDirection(DirectionOfMovement.LEFT);
//                break;
//                case "s": snake.updateDirection(DirectionOfMovement.DOWN);
//                break;
//                case "d": snake.updateDirection(DirectionOfMovement.RIGHT);
//                break;
//                default: break;
//            }
//        }
//    }
//
//    private void render() {
//        // xóa màn hình giả lập
//        System.out.println("\n\n\n");
//
//        for (int y = 0; y < 6; y++) {
//            for (int x = 0; x < 6; x++) {
//                SnakePosition current = new SnakePosition(x, y);
//
//                if (current.equals(snake.getHead())) {
//                    System.out.print("() ");
//                } else if (snake.getBody().contains(current)) {
//                    System.out.print("0 ");
//                } else if (current.equals(food.getPosition())) {
//                    System.out.print("F ");
//                } else {
//                    System.out.print(". ");
//                }
//            }
//            System.out.println();
//        }
//    }

    public Snake getSnake() {
        return snake;
    }

    public Food getFood() {
        return food;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void changeDirection(DirectionOfMovement dir) {
        snake.updateDirection(dir);
    }
}
//class Main{
//    public static void main(String[] args) {
//        GameControl gm = new GameControl(5,5);
//        gm.gameLoop();
//    }
//}

class ArenaGame {

    public static void main(String[] args) {
        new GameFrame();
    }
}

