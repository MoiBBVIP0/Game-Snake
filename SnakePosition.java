package GameSnake;

class SnakePosition{
    // toạ độ dùng cho Snake và Food
    private int x;
    private int y;
    public SnakePosition(int x, int y){
        this.x = x;
        this.y = y;
    }
    // không có set để không bị thay đổi giá trị lung tung
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
    // kiểm tra vị trí lúc bị va chạm và ăn
    public boolean equals(Object otherPosition) {
        if (this == otherPosition) return true;
        if (otherPosition == null || getClass() != otherPosition.getClass()){
            return false;
        }
        SnakePosition other = (SnakePosition) otherPosition;
        return this.x == other.x && this.y == other.y;
    }
    // đi cùng với equals
    public int hashCode(){
        return 31 * x + y;
    }
    // bản sao
    public SnakePosition copy(){
        return new SnakePosition(this.x, this.y);
    }
}