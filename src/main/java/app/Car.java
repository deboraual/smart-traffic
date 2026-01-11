package app;

import java.util.List;

public class Car {

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    private double x, y;
    private double speed = 110;
    private Direction dir;
    private double timeSinceLastTurn = 0;
    private boolean resetOccurred = false;

    // 👉 CONTADORES DE VIRAGEM
    private int rightTurnsLeft = 3;
    private int leftTurnsLeft = 2;

    public Car(double x, double y, Direction dir) {
        this.x = x;
        this.y = y;
        this.dir = dir;
    }

    public void update(double dt,
                       TrafficLight light,
                       List<Car> allCars,
                       double[] vRoads,
                       double[] hRoads,
                       List<Pedestrian> pedestrians) {

        timeSinceLastTurn += dt;
        boolean shouldStop = false;

        /* 🚦 SEMÁFORO À FRENTE */
        if (light.getState() == TrafficLight.State.RED || light.getState() == TrafficLight.State.YELLOW) {

            for (double hy : hRoads) {

                double stopLineY = hy + 100;

                if (dir == Direction.UP && y > stopLineY && y - stopLineY < 80)
                    shouldStop = true;

                if (dir == Direction.DOWN && y < hy && hy - y < 80)
                    shouldStop = true;
            }
        }

        /* 🚶 PEÃO NA PASSADEIRA */
        for (Pedestrian p : pedestrians) {

            boolean inCrosswalk =
                    Math.abs(p.getY() % 600 - 100) < 40 ||
                            Math.abs(p.getY() % 600 - 700) < 40;

            if (!inCrosswalk) continue;

            double d = Math.hypot(x - p.getX(), y - p.getY());
            if (d > 60) continue;

            if (dir == Direction.UP && p.getY() < y) shouldStop = true;
            if (dir == Direction.DOWN && p.getY() > y) shouldStop = true;
        }

        /* 🚗 MOVIMENTO */
        if (!shouldStop) {
            switch (dir) {
                case UP -> y -= speed * dt;
                case DOWN -> y += speed * dt;
                case LEFT -> x -= speed * dt;
                case RIGHT -> x += speed * dt;
            }
        }

        /* 🛣 MANTER NA FAIXA */
        for (double vx : vRoads) {
            if (dir == Direction.UP && Math.abs(x - (vx + 75)) < 40)
                x = vx + 75;
            if (dir == Direction.DOWN && Math.abs(x - (vx + 25)) < 40)
                x = vx + 25;
        }

        if (Math.abs(x) > 4500 || Math.abs(y) > 4500)
            resetOccurred = true;
    }

    /* =========================
       🔄 LÓGICA DE VIRAGEM
       ========================= */
    public boolean canTurnRight() {
        return rightTurnsLeft > 0;
    }

    public boolean canTurnLeft() {
        return leftTurnsLeft > 0;
    }

    public void turnRight() {
        if (!canTurnRight()) return;

        dir = switch (dir) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        };

        rightTurnsLeft--;
        timeSinceLastTurn = 0;
    }

    public void turnLeft() {
        if (!canTurnLeft()) return;

        dir = switch (dir) {
            case UP -> Direction.LEFT;
            case LEFT -> Direction.DOWN;
            case DOWN -> Direction.RIGHT;
            case RIGHT -> Direction.UP;
        };

        leftTurnsLeft--;
        timeSinceLastTurn = 0;
    }

    /* ========================= */

    public boolean hasReset() { return resetOccurred; }
    public double getTimeSinceTurn() { return timeSinceLastTurn; }
    public Direction getDirection() { return dir; }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
}
