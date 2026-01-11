package app;

public class TrafficLight {

    public enum State { GREEN, YELLOW, RED }

    private State state = State.GREEN;
    private double timer = 0;

    public void update(double dt) {
        timer += dt;

        switch (state) {
            case GREEN -> { if (timer > 6) change(State.YELLOW); }
            case YELLOW -> { if (timer > 2) change(State.RED); }
            case RED -> { if (timer > 6) change(State.GREEN); }
        }
    }

    private void change(State s) {
        state = s;
        timer = 0;
    }

    public State getState() {
        return state;
    }
}
