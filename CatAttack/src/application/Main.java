package application;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import edu.princeton.cs.algs4.Bag;
import edu.princeton.cs.algs4.Queue;
import javafx.scene.input.MouseEvent;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;

/**
 * Main application environment where this tower game is run
 * 
 * @author Helen Le & Jose Lopez
 */
public class Main extends Application {

	// backend stuff
	private GameMap gameMap;
	private PathFinder pathFinder;
	private WaveTracker waveTracker;
	private DogShelter shelter;
	private CatShop shop;
	private Bag<Cat> placedCats;
	private Line[] crosswalkLines;
	private Image dogLoverSprite;
	private AnimationTimer gameLoop;
	private List<DogLovers> enemies = new ArrayList<>();
    private List<ImageView> enemySprites = new ArrayList<>();
    private Map<DogLovers, ImageView> enemyViews = new HashMap<>();

	// buttons and game fields
	@FXML
	private Pane rootPane;
	@FXML
	private Pane mapPane;
	@FXML
	private Label moneyLabel;
	@FXML
	private Label waveLabel;
	@FXML
	private Label healthLabel;
	@FXML
	private Button startWaveBtn;
	@FXML
	private Button cryingCatBtn;
	@FXML
	private Button boxCatBtn;
	@FXML
	private Button surprisedCatBtn;
	@FXML
	private Button sleepingCatBtn;

	// drag and drop
	private ImageView dragPreviewView;
	private String draggedCatType;
	private String draggedCatSpritePath;
	private int draggedCatCost;
	private int draggedCatRange;

	@Override
	public void start(Stage primaryStage) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/Main.fxml"));
			loader.setController(this);
			Parent root = loader.load();

			Scene scene = new Scene(root, 1024, 768);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.setResizable(false);
			primaryStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@FXML
	public void initialize() {
		gameMap = new GameMap();
		pathFinder = new PathFinder();
		waveTracker = new WaveTracker(0, 0, gameMap, pathFinder);
		shelter = new DogShelter(true, 100, (int) gameMap.getX(GameMap.SHELTER), (int) gameMap.getY(GameMap.SHELTER));
		shop = new CatShop(600);
		placedCats = new Bag<>();
		spawnEnemy(100, 10, 80);

		dogLoverSprite = new Image(getClass().getResourceAsStream("/application/enemySprites/DogLover/Office_Character_1_01.png"));

		drawCrosswalkIndicators();
		startGameLoop();
	}
	
	private ImageView createNewEnemy(int health, int attackPower, int speed, int spawn, Queue<Integer> route, String imagePath) {
		// Create a new enemy with the requested stats.
        DogLovers newEnemy = new DogLovers(true, health, attackPower, speed, (int) gameMap.getX(spawn), (int) gameMap.getY(spawn));
        newEnemy.setRoute(route, gameMap);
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
	
	private void spawnEnemy(int health, int attackPower, int speed) {
    	final String basicDogLover = "/application/enemySprites/DogLover/Office_Character_1_01.png";
    	
        int spawn = gameMap.getSpawnVertex();
        int destination = gameMap.getShelterVertex();

        Queue<Integer> route = pathFinder.findShortestPath(gameMap, spawn, destination);

        if (route.isEmpty()) {
            System.out.println("No available route!");
            return;
        }

        ImageView newSprite = createNewEnemy(health, attackPower, speed, spawn, route, basicDogLover);

        rootPane.getChildren().add(newSprite);

        System.out.println("Spawned enemy with " + health + " health.");
    }

	@FXML
	private void handleCatDragStart(MouseEvent event) {
		Object source = event.getSource();

		if (source == boxCatBtn) {
			draggedCatType = "BoxCat";
			draggedCatSpritePath = "/application/towerSprites/BoxCat/Box3_01.png";
			draggedCatCost = 200;
			draggedCatRange = 140;
		} else if (source == cryingCatBtn) {
			draggedCatType = "CryingCat";
			draggedCatSpritePath = "/application/towerSprites/CryingCat/FreeSprites_01.png";
			draggedCatCost = 200;
			draggedCatRange = 150;
		} else if (source == surprisedCatBtn) {
			draggedCatType = "SurprisedCat";
			draggedCatSpritePath = "/application/towerSprites/SurpriseCat/FreeSprites_05.png";
			draggedCatCost = 200;
			draggedCatRange = 160;
		} else if (source == sleepingCatBtn) {
			draggedCatType = "SleepingCat";
			draggedCatSpritePath = "/application/towerSprites/SleepingCat/FreeSprites_10.png";
			draggedCatCost = 200;
			draggedCatRange = 120;
		} else {
			return;
		}

		if (CatShop.getMoneyOwned() < draggedCatCost) {
			draggedCatType = null;
			return;
		}

		Image img = new Image(getClass().getResourceAsStream(draggedCatSpritePath));
		dragPreviewView = new ImageView(img);
		dragPreviewView.setFitWidth(48);
		dragPreviewView.setFitHeight(48);
		dragPreviewView.setPreserveRatio(true);
		dragPreviewView.setOpacity(0.75);
		dragPreviewView.setMouseTransparent(true);

		updateDragPosition(event.getSceneX(), event.getSceneY());
		rootPane.getChildren().add(dragPreviewView);
	}

	@FXML
	private void handleCatDragging(MouseEvent event) {
		if (dragPreviewView != null) {
			updateDragPosition(event.getSceneX(), event.getSceneY());
		}
	}

	@FXML
	private void handleCatDragRelease(MouseEvent event) {
		if (dragPreviewView == null) {
			return;
		}
		rootPane.getChildren().remove(dragPreviewView);
		dragPreviewView = null;

		Point2D dropPoint = mapPane.sceneToLocal(event.getSceneX(), event.getSceneY());

		if (mapPane.contains(dropPoint) && CatShop.spend(draggedCatCost)) {
			int x = (int) dropPoint.getX();
			int y = (int) dropPoint.getY();

			Cat newCat = new Cat(x, y, 20, 30, draggedCatRange, draggedCatType, draggedCatCost, true, 100);
			ImageView catView = new ImageView(new Image(getClass().getResourceAsStream(draggedCatSpritePath)));
			catView.setFitWidth(40);
			catView.setFitHeight(40);
			catView.setPreserveRatio(true);

			newCat.setSpriteView(catView);
			catView.setLayoutX(x - 24);
			catView.setLayoutY(y - 24);

			mapPane.getChildren().add(catView);
			placedCats.add(newCat);
		}
		draggedCatType = null;
		draggedCatSpritePath = null;
	}

	private void updateDragPosition(double sceneX, double sceneY) {
		Point2D localPoint = rootPane.sceneToLocal(sceneX, sceneY);
		dragPreviewView.setLayoutX(localPoint.getX() - 24);
		dragPreviewView.setLayoutY(localPoint.getY() - 24);
	}

	@FXML
	private void handleStartWave() {
		if (!waveTracker.isTimerRunning()) {
			waveTracker.addWave();

			System.out.println("Starting wave " + waveTracker.getWaveCount());
		}
	}
	
	private void updateGame(double deltaTime) {

    	// Update enemy spawning and movement.
        waveTracker.update(shelter, deltaTime);

        // Update the enemy sprites.
        updateEnemySprites();
    }
	
	private void updateEnemySprites() {

	    Set<DogLovers> activeEnemies = new HashSet<>();

	    // Get all currently active enemies.
	    for (DogLovers enemy : waveTracker.getActiveEnemies()) {

	        activeEnemies.add(enemy);

	        ImageView sprite = enemyViews.get(enemy);

	        // Create a sprite if this enemy doesn't have one yet.
	        if (sprite == null) {

	            sprite = new ImageView(dogLoverSprite);

	            sprite.setFitWidth(24);
	            sprite.setFitHeight(24);
	            sprite.setPreserveRatio(true);
	            sprite.setMouseTransparent(true);

	            // Center the sprite on its intersection coordinates.
	            sprite.setTranslateX(-12);
	            sprite.setTranslateY(-12);

	            enemy.setSpriteView(sprite);

	            enemyViews.put(enemy, sprite);

	            mapPane.getChildren().add(sprite);
	        }
	    }

	    // Remove sprites belonging to enemies no longer active.
	    Iterator<Map.Entry<DogLovers, ImageView>> iterator =
	        enemyViews.entrySet().iterator();

	    while (iterator.hasNext()) {

	        Map.Entry<DogLovers, ImageView> entry = iterator.next();

	        if (!activeEnemies.contains(entry.getKey())) {

	            mapPane.getChildren().remove(entry.getValue());

	            iterator.remove();
	        }
	    }
	}

	private void drawCrosswalkIndicators() {
		// TODO
	}

	private void updateCrosswalkVisuals() {
		// TODO
	}

	private void startGameLoop() {
		gameLoop = new AnimationTimer() {

			private long lastTime = 0;

			@Override
			public void handle(long now) {

				if (lastTime == 0) {
					lastTime = now;
					return;
				}

				double deltaTime = (now - lastTime) / 1_000_000_000.0;

				lastTime = now;

				// Prevent large jumps.
				deltaTime = Math.min(deltaTime, 0.05);

				updateGame(deltaTime);
			}
		};

		gameLoop.start();
	}
	
	private int shelterHealth() {
        return shelter.getHealth();
    }

	public static void main(String[] args) {
		launch(args);
	}
}
