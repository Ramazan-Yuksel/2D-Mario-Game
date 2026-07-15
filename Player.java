public class Player extends GameObject {
    public Player(String path, double w, double h) {
        super("assets/Player(22x26x11).png", 22, 26);
    }
    @Override
    public void update() {
        animate(11, 3);
    }
}