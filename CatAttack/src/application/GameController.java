package application;

import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import edu.princeton.cs.algs4.Queue;

/**
 * TODO
 * 
 * @author helen Le & Jose Lopez
 */
public class GameController {

    @FXML
    private Pane gameLayer;

    private GameMap map;
    private PathFinder pathFinder;

    private DogLovers enemy;
    private DogShelter shelter;

    private ImageView enemySprite;

    private AnimationTimer gameLoop;
    private long lastTime = 0;

    @FXML
    public void initialize() {

        // Create game objects.
        map = new GameMap();
        pathFinder = new PathFinder();
        shelter = new DogShelter(true, 100, (int) map.getX(map.getShelterVertex()), (int) map.getY(map.getShelterVertex()));
        spawnEnemy();
        startGameLoop();
    }

    private void spawnEnemy() {

        int spawn = map.getSpawnVertex();
        int destination = map.getShelterVertex();

        // Calculate the shortest route.
        Queue<Integer> route = pathFinder.findShortestPath(map, spawn, destination);

        if (route.isEmpty()) {
            System.out.println("No available route!");
            return;
        }

        System.out.println("Enemy route: " + route);

        // Create enemy at the spawn.
        enemy = new DogLovers(true, 100, 10, 80, (int) map.getX(spawn), (int) map.getY(spawn));

        // Assign its route.
        enemy.setRoute(route, map);

        Image enemyImage = new Image(getClass().getResourceAsStream("/application/enemySprites/DogLover/Office_Character_1_01.png"));
        	enemySprite = new ImageView(enemyImage);

        	enemySprite.setFitWidth(24);
        	enemySprite.setFitHeight(24);
        	enemySprite.setPreserveRatio(true);

        	enemySprite.setLayoutX(enemy.getX() - 16);
        	enemySprite.setLayoutY(enemy.getY() - 16);

        	gameLayer.getChildren().add(enemySprite);
    }

    private void startGameLoop() {

        gameLoop = new AnimationTimer() {

            @Override
            public void handle(long now) {

                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                // Calculate elapsed time in seconds.
                double deltaTime = (now - lastTime) / 1_000_000_000.0;

                lastTime = now;
                // Prevent a large jump after a pause.
                deltaTime = Math.min(deltaTime, 0.05);
                updateGame(deltaTime);
            }
        };

        gameLoop.start();
    }

    private void updateGame(double deltaTime) {

        if (enemy == null || !enemy.isAlive()) {
            return;
        }

        // Move enemy along its route.
        boolean reachedShelter =
            enemy.updateMovement(map, shelter, deltaTime);

        // Update the JavaFX sprite.
        enemySprite.setLayoutX(enemy.getX() - 16);
        enemySprite.setLayoutY(enemy.getY() - 16);

        if (reachedShelter) {
            System.out.println("Enemy reached the shelter!");

            System.out.println(
                "Shelter health: " + shelterHealth()
            );

            gameLoop.stop();
        }
    }

    private int shelterHealth() {
        return shelter.getHealth();
    }
}