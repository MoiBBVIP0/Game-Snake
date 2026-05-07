package GameSnake;

import java.util.List;
import java.util.ArrayList;

public class Snake {
    private List<SnakePosition> snakes;
    private DirectionOfMovement currDirection;
    public Snake(DirectionOfMovement currDirection){
        snakes =  new ArrayList<>();
        this.currDirection = currDirection;
        snakes.add(new SnakePosition(1,3));
        snakes.add(new SnakePosition(1,2));
        snakes.add(new SnakePosition(1,1));
    }
    // hướng đi hợp lệ sẽ được đổi vị trí
    public void updateDirection(DirectionOfMovement direct){
        if (direct == null)return;
        if (!currDirection.isOpposite(direct)){
            this.currDirection = direct;
        }
    }
    // kiểm tra cập nhật đầu mới
    public SnakePosition calculateNewHead(){
        SnakePosition head = getHead();
        return currDirection.nextPosition(head);
    }
    // thêm đầu và kiểm tra đuôi
    public void move(boolean grow){
        SnakePosition newHead = calculateNewHead();
        snakes.add(0,newHead);
        if (!grow){
            snakes.remove(snakes.size() - 1);
        }
    }
    // tự cắn
    public boolean isCollidingWithBody(SnakePosition position){
        for (int i = 0; i < snakes.size(); i++) {
            if (position.equals(snakes.get(i))){
                return true;
            }
        }
        return false;
    }
    // trả về vị trí đầu
    public SnakePosition getHead(){
        return snakes.get(0);
    }
    // trả về vị trí thân
    public List<SnakePosition> getBody(){
        return snakes;
    }
}
