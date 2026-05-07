package GameSnake;


public enum DirectionOfMovement {
    // enum với các yêu cầu lên , xuống, trái , phải
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);
    private int dx;
    private int dy;
    DirectionOfMovement(int dx, int dy){
        this.dx = dx;
        this.dy =dy;
    }
    // kiểm tra quay đầu 180 (không cho phép)
    public boolean isOpposite(DirectionOfMovement other){
        if (other == null) return false;
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }
    // cập nhật vị trí mới
    public SnakePosition nextPosition(SnakePosition current){
        return new SnakePosition(current.getX() + dx, current.getY() + dy);
    }
}
