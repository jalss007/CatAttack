package application;

import java.util.ArrayList;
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

    private DogShelter shelter;

    private AnimationTimer gameLoop;
    private long lastTime = 0;
    private List<DogLovers> enemies = new ArrayList<>();
    private List<ImageView> enemySprites = new ArrayList<>();

    @FXML
    public void initialize() {

        // Create game objects.
        map = new GameMap();
        pathFinder = new PathFinder();
        shelter = new DogShelter(true, 100, (int) map.getX(map.getShelterVertex()), (int) map.getY(map.getShelterVertex()));
        spawnEnemy(100, 10, 80);
        startGameLoop();
    }

    private void spawnEnemy(int health, int attackPower, int speed) {
    	final String basicDogLover = "/application/enemySprites/DogLover/Office_Character_1_01.png";
    	
        int spawn = map.getSpawnVertex();
        int destination = map.getShelterVertex();

        Queue<Integer> route = pathFinder.findShortestPath(map, spawn, destination);

        if (route.isEmpty()) {
            System.out.println("No available route!");
            return;
        }

        ImageView newSprite = createNewEnemy(health, attackPower, speed, spawn, route, basicDogLover);

        gameLayer.getChildren().add(newSprite);

        System.out.println("Spawned enemy with " + health + " health.");
    }

	private ImageView createNewEnemy(int health, int attackPower, int speed, int spawn, Queue<Integer> route, String imagePath) {
		// Create a new enemy with the requested stats.
        DogLovers newEnemy = new DogLovers(true, health, attackPower, speed, (int) map.getX(spawn), (int) map.getY(spawn));
        newEnemy.setRoute(route, map);
        // Create its JavaFX sprite.
        Image enemyImage = new Image(getClass().getResourceAsStream(imagePath));
        ImageView newSprite = new ImageView(enemyImage);
        newSprite.setFitWidth(24);
        newSprite.setFitHeight(24);
        newSprite.setPreserveRatio(true);
        newSprite.setLayoutX(newEnemy.getX() - 10);
        newSprite.setLayoutY(newEnemy.getY() + 10);

        // Store both objects.
        enemies.add(newEnemy);
        enemySprites.add(newSprite);
		return newSprite;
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

        // Loop through all active enemies.
        for (int i = enemies.size() - 1; i >= 0; i--) {

            DogLovers enemy = enemies.get(i);
            ImageView enemySprite = enemySprites.get(i);

            // Move this enemy.
            boolean reachedShelter =
                enemy.updateMovement(map, shelter, deltaTime);

            // Update this enemy's sprite position.
            enemySprite.setLayoutX(enemy.getX() - 10);
            enemySprite.setLayoutY(enemy.getY() + 10);

            // Check if enemy died or reached the shelter.
            if (!enemy.isAlive()) {

                if (reachedShelter) {
                    System.out.println("Enemy reached the shelter!");
                    System.out.println("Shelter health: " + shelterHealth());
                }

                // Remove sprite from the JavaFX game layer.
                gameLayer.getChildren().remove(enemySprite);

                // Remove enemy and sprite from their lists.
                enemies.remove(i);
                enemySprites.remove(i);
            }
        }
    }

    private int shelterHealth() {
        return shelter.getHealth();
    }
}