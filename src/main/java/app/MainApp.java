package app;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.util.*;

public class MainApp extends Application {

    private TrafficLight trafficLight;
    private Car playerCar;
    private List<Car> npcCars = new ArrayList<>();
    private List<Building> buildings = new ArrayList<>();
    private List<Pedestrian> pedestrians = new ArrayList<>();
    private Random random = new Random();

    private double[] vRoads = {150, 800, 1450};
    private double[] hRoads = {100, 700};

    @Override
    public void start(Stage stage) {

        trafficLight = new TrafficLight();
        resetSimulation();

        Canvas canvas = new Canvas(900, 600);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        new AnimationTimer() {
            long last = 0;

            @Override
            public void handle(long now) {
                if (last == 0) {
                    last = now;
                    return;
                }

                double dt = (now - last) / 1e9;
                last = now;

                trafficLight.update(dt);
                updatePhysics(dt);

                if (playerCar.hasReset()) resetSimulation();
                draw(gc);
            }
        }.start();

        stage.setScene(new Scene(new StackPane(canvas)));
        stage.setTitle("City Simulation");
        stage.show();
    }

    private void updatePhysics(double dt) {

        if (random.nextDouble() < 0.02) spawnNPC();
        if (random.nextDouble() < 0.01) spawnPedestrian();

        playerCar.update(dt, trafficLight, npcCars, vRoads, hRoads, pedestrians);
        checkTurns(playerCar);

        for (Car npc : npcCars) {
            npc.update(dt, trafficLight, npcCars, vRoads, hRoads, pedestrians);
            checkTurns(npc);
        }

        for (Pedestrian p : pedestrians)
            p.update(dt, trafficLight);

        npcCars.removeIf(Car::hasReset);
        pedestrians.removeIf(p -> !p.isActive());
    }

    private void checkTurns(Car c) {
        if (c.getTimeSinceTurn() > 0.6) {

            for (double vx : vRoads) {
                for (double hy : hRoads) {

                    double cx = vx + 50;
                    double cy = hy + 45;

                    if (Math.abs(c.getX() - cx) < 12 && Math.abs(c.getY() - cy) < 12) {

                        // 👉 Prioridade: direita → esquerda → seguir em frente
                        if (c.canTurnRight()) {
                            c.turnRight();
                        } else if (c.canTurnLeft()) {
                            c.turnLeft();
                        }

                        c.setX(cx);
                        c.setY(cy);
                    }
                }
            }
        }

    }

    private void spawnNPC() {
        double roadX = vRoads[random.nextInt(vRoads.length)];
        boolean up = random.nextBoolean();

        double x = up ? roadX + 75 : roadX + 25;
        double y = up ? playerCar.getY() + 700 : playerCar.getY() - 700;

        npcCars.add(new Car(x, y, up ? Car.Direction.UP : Car.Direction.DOWN));
    }

    private void spawnPedestrian() {
        double vx = vRoads[random.nextInt(vRoads.length)];
        double hy = hRoads[random.nextInt(hRoads.length)];
        pedestrians.add(new Pedestrian(vx - 50, hy + 40, Pedestrian.Direction.HORIZONTAL));
    }

    private void draw(GraphicsContext gc) {

        gc.setFill(Color.web("#27ae60"));
        gc.fillRect(0, 0, 900, 600);

        gc.save();
        gc.translate(450 - playerCar.getX(), 300 - playerCar.getY());

        drawCityLayout(gc);

        for (Building b : buildings) {
            gc.setFill(Color.web("#7f8c8d"));
            gc.fillRect(b.x, b.y, b.w, b.h);
            gc.setStroke(Color.BLACK);
            gc.strokeRect(b.x, b.y, b.w, b.h);
        }

        for (Pedestrian p : pedestrians) {
            gc.setFill(Color.web("#e67e22"));
            gc.fillOval(p.getX(), p.getY(), 12, 12);
        }

        for (Car npc : npcCars)
            drawVehicle(gc, npc, Color.web("#3498db"));

        drawVehicle(gc, playerCar, Color.web("#e74c3c"));

        gc.restore();
    }

    private void drawCityLayout(GraphicsContext gc) {

        gc.setFill(Color.web("#2f3640"));

        for (double vx : vRoads)
            gc.fillRect(vx, -5000, 100, 10000);

        for (double hy : hRoads)
            gc.fillRect(-5000, hy, 10000, 90);

        gc.setFill(Color.web("#b2bec3"));

        for (double vx : vRoads) {
            gc.fillRect(vx - 30, -5000, 30, 10000);
            gc.fillRect(vx + 100, -5000, 30, 10000);
        }

        for (double hy : hRoads) {
            gc.fillRect(-5000, hy - 25, 10000, 25);
            gc.fillRect(-5000, hy + 90, 10000, 25);
        }

        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(2);
        gc.setLineDashes(20, 15);

        for (double vx : vRoads)
            gc.strokeLine(vx + 50, -5000, vx + 50, 10000);

        for (double hy : hRoads)
            gc.strokeLine(-5000, hy + 45, 10000, hy + 45);

        gc.setLineDashes(null);

        for (double vx : vRoads) {
            for (double hy : hRoads) {
                drawCrosswalk(gc, vx, hy - 35);
                drawCrosswalk(gc, vx, hy + 95);
                drawTrafficLight(gc, vx + 110, hy + 55);
            }
        }
    }

    private void drawCrosswalk(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.WHITE);
        for (int i = 0; i < 6; i++)
            gc.fillRect(x + i * 18 + 4, y, 10, 30);
    }

    private void drawTrafficLight(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, 15, 40);

        gc.setFill(trafficLight.getState() == TrafficLight.State.RED ? Color.RED : Color.DARKRED);
        gc.fillOval(x + 2, y + 2, 11, 11);

        gc.setFill(trafficLight.getState() == TrafficLight.State.YELLOW ? Color.YELLOW : Color.GOLDENROD);
        gc.fillOval(x + 2, y + 14, 11, 11);

        gc.setFill(trafficLight.getState() == TrafficLight.State.GREEN ? Color.LIME : Color.DARKGREEN);
        gc.fillOval(x + 2, y + 26, 11, 11);
    }

    private void drawVehicle(GraphicsContext gc, Car v, Color c) {
        gc.save();
        gc.translate(v.getX(), v.getY());

        if (v.getDirection() == Car.Direction.DOWN) gc.rotate(180);
        if (v.getDirection() == Car.Direction.RIGHT) gc.rotate(90);
        if (v.getDirection() == Car.Direction.LEFT) gc.rotate(-90);

        gc.setFill(Color.rgb(0, 0, 0, 0.3));
        gc.fillRoundRect(-12, -20, 24, 44, 8, 8);

        gc.setFill(c);
        gc.fillRoundRect(-12, -22, 24, 44, 8, 8);

        gc.setFill(Color.web("#81ecec"));
        gc.fillRect(-10, -15, 20, 10);

        gc.restore();
    }

    private void resetSimulation() {

        playerCar = new Car(vRoads[0] + 75, 600, Car.Direction.UP);

        npcCars.clear();
        pedestrians.clear();
        buildings.clear();

        for (int i = 0; i < 200; i++) {
            double bx = random.nextInt(5000) - 2500;
            double by = random.nextInt(5000) - 2500;

            boolean onRoad = false;
            for (double vx : vRoads)
                if (bx + 100 > vx && bx < vx + 120) onRoad = true;
            for (double hy : hRoads)
                if (by + 100 > hy && by < hy + 110) onRoad = true;

            if (!onRoad) {
                double size = random.nextBoolean() ? 60 : 100;
                double h = random.nextBoolean() ? size : size * 1.5;
                buildings.add(new Building(bx, by, size, h));
            }
        }
    }

    public static class Building {
        double x, y, w, h;
        public Building(double x, double y, double w, double h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
