package app;

public class Pedestrian {

    public enum Direction { HORIZONTAL, VERTICAL }

    private double x, y;
    private double speed = 40;
    private Direction dir;
    private boolean active = true;

    public Pedestrian(double x, double y, Direction dir) {
        this.x = x;
        this.y = y;
        this.dir = dir;
    }

    public void update(double dt, TrafficLight light) {
        if (light.getState() == TrafficLight.State.RED) {
            if (dir == Direction.HORIZONTAL) x += speed * dt;
            else y += speed * dt;
        }

        if (x > 4000 || x < -4000 || y > 4000 || y < -4000)
            active = false;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isActive() { return active; }
}
