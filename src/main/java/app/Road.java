package app;

public class Road {
    private double x;
    private double height;

    public Road(double x, double height) {
        this.x = x;
        this.height = height;
    }

    public double getY() {
        return x;
    }
    public double getX() { return x; }
    public double getHeight() { return height; }
    public double getWidth() { return 100; } // Largura fixa da estrada
}
