package application;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import edu.princeton.cs.algs4.Bag;
import javafx.scene.input.MouseEvent;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.control.ProgressBar;

/**
 * Main application environment where the tower game is run
 * 
 * @author Helen Le & Jose Lopez
 */
public class Main extends Application {

	// backend stuff
	private int startingShelterHealth = 200; // Should be 200 when actually playing, can be set higher for testing
	private boolean gameOver = false;
	private boolean gameWon = false;
	private GameMap gameMap;
	private PathFinder pathFinder;
	private WaveTracker waveTracker;
	private DogShelter shelter;
	private CatShop shop;
	private Bag<Cat> placedCats;
	private AnimationTimer gameLoop;
	private Map<DogLovers, ImageView> enemyViews = new HashMap<>();
	private Map<DogLovers, Label> enemyNameLabels = new HashMap<>();
	private Map<DogLovers, Label> enemyHealthLabels = new HashMap<>();
	private List<Circle> crosswalkIndicators = new ArrayList<>();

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
	private Button cryingCatBtn;
	@FXML
	private Button boxCatBtn;
	@FXML
	private Button surprisedCatBtn;
	@FXML
	private Button sleepingCatBtn;
	@FXML
	private Button startWaveBtn;
	@FXML
	private Label shelterLabel;
	@FXML
	private ProgressBar shelterHealthBar;
	@FXML
	private VBox gameOverBox;
	@FXML
	private VBox winBox;

	// drag and drop
	private ImageView dragPreviewView;
	private String draggedCatType;
	private String draggedCatSpritePath;
	private int draggedCatCost;
	private int draggedCatRange;

	/**
	 * Starts the scene
	 */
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

	/**
	 * Initializes the game, defines starting values
	 */
	@FXML
	public void initialize() {
		gameMap = new GameMap();
		pathFinder = new PathFinder();
		waveTracker = new WaveTracker(0, 0, gameMap, pathFinder);
		shelter = new DogShelter(true, startingShelterHealth, (int) gameMap.getX(GameMap.SHELTER),
				(int) gameMap.getY(GameMap.SHELTER));
		shop = new CatShop(400);
		placedCats = new Bag<>();

		createCrosswalkIndicators();
		setShelterLabels();
		startGameLoop();
		updateGameLabels();
	}

	/**
	 * Allows the user to drag a cat tower from the menu to the map if 
	 * the player has enough money
	 * 
	 * @param event
	 */
	@FXML
	private void handleCatDragStart(MouseEvent event) {
		Object source = event.getSource();

		if (source == boxCatBtn) {
			draggedCatType = "BoxCat";
			draggedCatSpritePath = "/application/towerSprites/boxCat.gif";
			draggedCatCost = 200;
			draggedCatRange = 140;
		} else if (source == cryingCatBtn) {
			draggedCatType = "CryingCat";
			draggedCatSpritePath = "/application/towerSprites/cryingCat.gif";
			draggedCatCost = 200;
			draggedCatRange = 150;
		} else if (source == surprisedCatBtn) {
			draggedCatType = "SurprisedCat";
			draggedCatSpritePath = "/application/towerSprites/surprisedCat.gif";
			draggedCatCost = 200;
			draggedCatRange = 160;
		} else if (source == sleepingCatBtn) {
			draggedCatType = "SleepingCat";
			draggedCatSpritePath = "/application/towerSprites/sleepingCat.gif";
			draggedCatCost = 200;
			draggedCatRange = 120;
		} else {
			return;
		}

		if (CatShop.getMoneyOwned() < draggedCatCost) {
			draggedCatType = null;
			return;
		}

		selectCatButton((Button) source);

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

	/**
	 * Calls updateDragPosition
	 * 
	 * @param event
	 */
	@FXML
	private void handleCatDragging(MouseEvent event) {
		if (dragPreviewView != null) {
			updateDragPosition(event.getSceneX(), event.getSceneY());
		}
	}

	/**
	 * Creates a new cat tower based on the cat dragged onto the screen
	 * 
	 * @param event
	 */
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
		selectCatButton(null);
		updateGameLabels();
	}

	/**
	 * Allows the user to drag the cats from the shop around dynamically
	 * 
	 * @param sceneX
	 * @param sceneY
	 */
	private void updateDragPosition(double sceneX, double sceneY) {
		Point2D localPoint = rootPane.sceneToLocal(sceneX, sceneY);
		dragPreviewView.setLayoutX(localPoint.getX() - 24);
		dragPreviewView.setLayoutY(localPoint.getY() - 24);
	}

	/**
	 * Updates stats each wave
	 */
	@FXML
	private void handleStartWave() {

		if (!waveTracker.isTimerRunning()) {

			waveTracker.addWave();

			updateCrosswalkVisuals();

			updateGameLabels();

			updateCrosswalkVisuals();

			System.out.println("Starting wave " + waveTracker.getWaveCount());
		}
	}

	/**
	 * Updates all game components live.
	 * 
	 * @param deltaTime
	 */
	private void updateGame(double deltaTime) {

		// Update enemy spawning and movement
		waveTracker.update(shelter, deltaTime);

		// update money throughout waves
		updateGameLabels();

		// Update the enemy sprites
		updateEnemySprites();

		// Checks if game has ended
		checkGameOver();

		// Checks if player has won
		checkVictory();

		// Updates shelter health bar
		updateShelterHealth();

		// updates cat attacking
		updateCatAttacks(deltaTime);
	}

	/**
	 * Cat towers attack enemies within a certain radius
	 * 
	 * @param deltaTime
	 */
	private void updateCatAttacks(double deltaTime) {
		for (Cat cat : placedCats) {
			DogLovers hitEnemy = cat.attack(waveTracker.getActiveEnemies(), deltaTime);
			if (hitEnemy != null) {
				playAttackCue(cat, hitEnemy);
			}
		}
	}

	/**
	 * Plays an attack effect according to the cat type
	 * 
	 * @param cat
	 * @param enemy
	 */
	private void playAttackCue(Cat cat, DogLovers enemy) {
		double startX = cat.getX();
		double startY = cat.getY();
		double endX = enemy.getX();
		double endY = enemy.getY();
		String type = cat.getAttackType();

		if (cat.getSpriteView() != null) {
			ScaleTransition pop = new ScaleTransition(Duration.millis(120), cat.getSpriteView());
			pop.setFromX(1.25);
			pop.setFromY(1.25);
			pop.setToX(1.0);
			pop.setToY(1.0);
			pop.play();
		}

		// visual SFX by cat type
		if ("CryingCat".equals(type)) {
			// projectile
			Circle tear = new Circle(startX, startY, 5, Color.DEEPSKYBLUE);
			tear.setStroke(Color.WHITE);
			tear.setMouseTransparent(true);
			mapPane.getChildren().add(tear);

			TranslateTransition fly = new TranslateTransition(Duration.millis(150), tear);
			fly.setToX(endX - startX);
			fly.setToY(endY - startY);
			fly.setOnFinished(e -> mapPane.getChildren().remove(tear));
			fly.play();

		} else if ("SurprisedCat".equals(type)) {
			// beam
			Line beam = new Line(startX, startY, endX, endY);
			beam.setStroke(Color.GOLD);
			beam.setStrokeWidth(4.0);
			beam.setMouseTransparent(true);
			mapPane.getChildren().add(beam);

			FadeTransition fade = new FadeTransition(Duration.millis(140), beam);
			fade.setFromValue(1.0);
			fade.setToValue(0.0);
			fade.setOnFinished(e -> mapPane.getChildren().remove(beam));
			fade.play();

		} else if ("SleepingCat".equals(type)) {
			// attack ring
			Circle wave = new Circle(startX, startY, 15);
			wave.setFill(Color.TRANSPARENT);
			wave.setStroke(Color.MEDIUMPURPLE);
			wave.setStrokeWidth(3.0);
			wave.setMouseTransparent(true);
			mapPane.getChildren().add(wave);

			ScaleTransition expand = new ScaleTransition(Duration.millis(250), wave);
			expand.setToX(cat.getAttackRange() / 15.0);
			expand.setToY(cat.getAttackRange() / 15.0);

			FadeTransition fade = new FadeTransition(Duration.millis(250), wave);
			fade.setFromValue(0.9);
			fade.setToValue(0.0);
			fade.setOnFinished(e -> mapPane.getChildren().remove(wave));

			expand.play();
			fade.play();

		} else {
			// BoxCat heart
			Label heart = new Label("♥");
			heart.setStyle("-fx-text-fill: crimson; -fx-font-size: 22px; -fx-font-weight: bold;");
			heart.setLayoutX(endX - 8);
			heart.setLayoutY(endY - 14);
			heart.setMouseTransparent(true);
			mapPane.getChildren().add(heart);

			ScaleTransition grow = new ScaleTransition(Duration.millis(220), heart);
			grow.setFromX(0.6);
			grow.setFromY(0.6);
			grow.setToX(1.3);
			grow.setToY(1.3);

			TranslateTransition floatHeart = new TranslateTransition(Duration.millis(220), heart);
			floatHeart.setByY(-18);

			FadeTransition fadeHeart = new FadeTransition(Duration.millis(220), heart);
			fadeHeart.setFromValue(1.0);
			fadeHeart.setToValue(0.0);
			fadeHeart.setOnFinished(e -> mapPane.getChildren().remove(heart));

			grow.play();
			floatHeart.play();
			fadeHeart.play();
		}

		Label dmgText = new Label("-" + cat.getAttackPower());
		dmgText.setStyle(
				"-fx-text-fill: #ffeb3b; -fx-font-weight: bold; -fx-font-size: 11px; -fx-effect: dropshadow(one-pass-box, black, 2, 1.0, 0, 0);");
		dmgText.setLayoutX(endX - 10);
		dmgText.setLayoutY(endY - 30);
		dmgText.setMouseTransparent(true);
		mapPane.getChildren().add(dmgText);

		TranslateTransition floatUp = new TranslateTransition(Duration.millis(350), dmgText);
		floatUp.setByY(-20);

		FadeTransition fadeText = new FadeTransition(Duration.millis(350), dmgText);
		fadeText.setFromValue(1.0);
		fadeText.setToValue(0.0);
		fadeText.setOnFinished(e -> mapPane.getChildren().remove(dmgText));

		floatUp.play();
		fadeText.play();
	}

	/**
	 * Determines the next enemy sprite and loads it
	 */
	private void updateEnemySprites() {

		Set<DogLovers> activeEnemies = new HashSet<>();

		for (DogLovers enemy : waveTracker.getActiveEnemies()) {

			activeEnemies.add(enemy);

			ImageView sprite = enemyViews.get(enemy);

			if (sprite == null) {

				// Load this enemy's individual sprite.
				Image enemyImage = new Image(getClass().getResourceAsStream(enemy.getSpritePath()));

				sprite = new ImageView(enemyImage);

				if (enemy.isBoss()) {

					sprite.setFitWidth(90);
					sprite.setFitHeight(90);

					sprite.setTranslateX(-45);
					sprite.setTranslateY(-45);

				} else {

					sprite.setFitWidth(32);
					sprite.setFitHeight(32);

					sprite.setTranslateX(-16);
					sprite.setTranslateY(-16);
				}

				sprite.setPreserveRatio(true);
				sprite.setMouseTransparent(true);

				enemy.setSpriteView(sprite);

				enemyViews.put(enemy, sprite);

				mapPane.getChildren().add(sprite);

				// Create name label.
				Label nameLabel = new Label(enemy.getEnemyName());

				nameLabel.setStyle("-fx-text-fill: white;" + "-fx-background-color: black;" + "-fx-padding: 0 5 2 5;"
						+ "-fx-font-size: 8px;");

				nameLabel.setMouseTransparent(true);

				enemyNameLabels.put(enemy, nameLabel);

				mapPane.getChildren().add(nameLabel);

				// Create health label.
				Label healthLabel = new Label();

				healthLabel.setStyle("-fx-text-fill: lightgreen;" + "-fx-background-color: black;"
						+ "-fx-padding: 0 5 2 5;" + "-fx-font-size: 8px;");

				healthLabel.setMouseTransparent(true);

				enemyHealthLabels.put(enemy, healthLabel);

				mapPane.getChildren().add(healthLabel);
			}

			// Update health text.
			Label healthLabel = enemyHealthLabels.get(enemy);

			healthLabel.setText("HP: " + enemy.getHealth());

			// Position labels above enemy.
			Label nameLabel = enemyNameLabels.get(enemy);

			nameLabel.setLayoutX(enemy.getX() - 30);
			nameLabel.setLayoutY(enemy.getY() - 42);

			healthLabel.setLayoutX(enemy.getX() - 20);
			healthLabel.setLayoutY(enemy.getY() - 24);
		}

		// Remove sprites and labels when enemies disappear.
		Iterator<Map.Entry<DogLovers, ImageView>> iterator = enemyViews.entrySet().iterator();

		while (iterator.hasNext()) {

			Map.Entry<DogLovers, ImageView> entry = iterator.next();

			DogLovers enemy = entry.getKey();

			if (!activeEnemies.contains(enemy)) {

				mapPane.getChildren().remove(entry.getValue());

				mapPane.getChildren().remove(enemyNameLabels.remove(enemy));

				mapPane.getChildren().remove(enemyHealthLabels.remove(enemy));

				iterator.remove();
			}
		}
	}

	/**
	 * Updates label values for in game feedback
	 */
	private void updateGameLabels() {
		waveLabel.setText("Wave: " + waveTracker.getWaveCount());
		moneyLabel.setText("Money: $" + shop.getMoneyOwned());
		if (startWaveBtn != null) {

			if (waveTracker.isTimerRunning()) {
				startWaveBtn.setText("WAVE IN PROGRESS");
				startWaveBtn.setDisable(true);
			} else {
				startWaveBtn.setText("START NEXT WAVE");
				startWaveBtn.setDisable(false);
			}
		}
	}

	/**
	 * Handles our game loop animation
	 */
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

	/**
	 * Sets shelter stats for our labels
	 */
	private void setShelterLabels() {
		// Initializing shelter labels
		shelterLabel = new Label("Dog Shelter");
		shelterHealthBar = new ProgressBar(1.0);

		shelterLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
		shelterLabel.setLayoutX(710);
		shelterLabel.setLayoutY(475);

		shelterHealthBar.setPrefWidth(120);
		shelterHealthBar.setLayoutX(695);
		shelterHealthBar.setLayoutY(500);

		mapPane.getChildren().addAll(shelterLabel, shelterHealthBar);
	}

	/**
	 * Updates shelter health bar
	 */
	private void updateShelterHealth() {
		double healthPercent = (double) shelter.getHealth() / shelter.getMaxHealth();

		shelterHealthBar.setProgress(healthPercent);
	}

	/**
	 * Helps determine if game has ended when shelter is destroyed
	 */
	private void checkGameOver() {

		if (shelter.getHealth() <= 0 && !gameOver) {

			gameOver = true;

			// Stop enemies from moving while game-over screen is displayed.
			if (gameLoop != null) {
				gameLoop.stop();
			}

			showGameOverScreen();
		}
	}

	/**
	 * Showcases game over screen when game ends
	 */
	private void showGameOverScreen() {
		gameOverBox = new VBox(20);

		Label gameOverLabel = new Label("GAME OVER!");
		gameOverLabel.setStyle("-fx-text-fill: #ff4d4d;" + "-fx-font-size: 32px;" + "-fx-font-weight: bold;");

		Label messageLabel = new Label("Your Shelter Has Fallen!");
		messageLabel.setStyle("-fx-text-fill: white;" + "-fx-font-size: 18px;");

		Button restartButton = new Button("Restart Game");
		restartButton.setStyle("-fx-font-size: 16px;" + "-fx-font-weight: bold;" + "-fx-padding: 10 20 10 20;");

		gameOverBox.getChildren().addAll(gameOverLabel, messageLabel, restartButton);

		gameOverBox.setAlignment(Pos.CENTER);
		gameOverBox.setStyle(
				"-fx-background-color: rgba(0, 0, 0, 0.9);" + "-fx-padding: 30 40 30 40;" + "-fx-background-radius: 12;"
						+ "-fx-border-color: white;" + "-fx-border-width: 2;" + "-fx-border-radius: 12;");

		gameOverBox.setLayoutX(360);
		gameOverBox.setLayoutY(280);

		mapPane.getChildren().add(gameOverBox);
		gameOverBox.toFront();

		restartButton.setOnAction(event -> restartGame());
	}

	/**
	 * Allows for restarting game by baselining stats and deleting placed towers
	 */
	private void restartGame() {

		// Stop the existing game loop.
		if (gameLoop != null) {
			gameLoop.stop();
			gameLoop = null;
		}

		// Remove all placed cat tower sprites.
		if (placedCats != null) {
			for (Cat cat : placedCats) {
				mapPane.getChildren().remove(cat.getSpriteView());
			}
		}

		// Reset the cat collection.
		placedCats = new Bag<>();

		// Remove all enemy sprites.
		for (ImageView sprite : enemyViews.values()) {
			mapPane.getChildren().remove(sprite);
		}

		// Remove enemy name labels.
		for (Label label : enemyNameLabels.values()) {
			mapPane.getChildren().remove(label);
		}

		// Remove enemy health labels.
		for (Label label : enemyHealthLabels.values()) {
			mapPane.getChildren().remove(label);
		}

		// Clear enemy tracking collections.
		enemyViews.clear();
		enemyNameLabels.clear();
		enemyHealthLabels.clear();

		// Remove the game-over screen.
		if (gameOverBox != null) {
			mapPane.getChildren().remove(gameOverBox);
			gameOverBox = null;
		}

		// Remove the victory screen.
		if (winBox != null) {
			mapPane.getChildren().remove(winBox);
			winBox = null;
		}

		gameWon = false;

		// Reset game state.
		gameOver = false;

		for (Circle indicator : crosswalkIndicators) {
			mapPane.getChildren().remove(indicator);
		}

		crosswalkIndicators.clear();

		gameMap = new GameMap();
		createCrosswalkIndicators();
		pathFinder = new PathFinder();

		waveTracker = new WaveTracker(0, 0, gameMap, pathFinder);

		shelter = new DogShelter(true, 200, (int) gameMap.getX(GameMap.SHELTER), (int) gameMap.getY(GameMap.SHELTER));

		// Reset player money.
		shop = new CatShop(400);

		// Reset UI.
		updateShelterHealth();
		updateGameLabels();

		// Start exactly one new game loop.
		startGameLoop();

		System.out.println("Game successfully restarted!");
	}

	/**
	 * Determines visually which crosswalks are set to be crossable
	 */
	private void createCrosswalkIndicators() {

		crosswalkIndicators.clear();

		for (Crosswalk crosswalk : gameMap.getCrosswalks()) {

			double x1 = gameMap.getX(crosswalk.getFromVertex());
			double y1 = gameMap.getY(crosswalk.getFromVertex());

			double x2 = gameMap.getX(crosswalk.getToVertex());
			double y2 = gameMap.getY(crosswalk.getToVertex());

			// Position indicator halfway between intersections.
			double centerX = (x1 + x2) / 2;
			double centerY = (y1 + y2) / 2;

			Circle indicator = new Circle(centerX, centerY, 7);

			indicator.setStroke(Color.BLACK);
			indicator.setStrokeWidth(1);

			crosswalkIndicators.add(indicator);
			mapPane.getChildren().add(indicator);
		}

		updateCrosswalkVisuals();
	}

	/**
	 * Updates placed crosswalk indicators for when it switches
	 */
	private void updateCrosswalkVisuals() {

		Crosswalk[] crosswalks = gameMap.getCrosswalks();

		for (int i = 0; i < crosswalks.length; i++) {

			if (crosswalks[i].isOpen()) {
				crosswalkIndicators.get(i).setFill(Color.LIMEGREEN);
			} else {
				crosswalkIndicators.get(i).setFill(Color.RED);
			}
		}
	}

	/**
	 * Checks if winning conditions are met
	 */
	private void checkVictory() {

		if (!gameWon && waveTracker.getWaveCount() == 20 && waveTracker.isBossDefeated() && shelter.getHealth() > 0) {

			System.out.println("VICTORY CONDITION MET!");

			gameWon = true;

			if (gameLoop != null) {
				gameLoop.stop();
			}

			showVictoryScreen();
		}
	}

	/**
	 * Shows victory screen for when conditions have been met
	 */
	private void showVictoryScreen() {

		winBox = new VBox(20);

		Label victoryLabel = new Label("VICTORY!");

		victoryLabel.setStyle("-fx-text-fill: gold;" + "-fx-font-size: 36px;" + "-fx-font-weight: bold;");

		Label messageLabel = new Label("You defeated the Ultimate Good Boy!");

		messageLabel.setStyle("-fx-text-fill: white;" + "-fx-font-size: 18px;");

		Label completionLabel = new Label("LEVEL 20 CLEARED - THE SHELTER IS SAFE!");

		completionLabel.setStyle("-fx-text-fill: lightgreen;" + "-fx-font-size: 14px;");

		Button restartButton = new Button("Play Again");

		restartButton.setStyle("-fx-font-size: 16px;" + "-fx-font-weight: bold;" + "-fx-padding: 10 20 10 20;");

		winBox.getChildren().addAll(victoryLabel, messageLabel, completionLabel, restartButton);

		winBox.setAlignment(Pos.CENTER);

		winBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.92);" + "-fx-padding: 40;" + "-fx-background-radius: 12;"
				+ "-fx-border-color: gold;" + "-fx-border-width: 3;" + "-fx-border-radius: 12;");

		winBox.setLayoutX(280);
		winBox.setLayoutY(250);

		mapPane.getChildren().add(winBox);
		winBox.toFront();

		restartButton.setOnAction(event -> restartGame());
	}

	/**
	 * Determines style for when tower buttons are clicked
	 * 
	 * @param buttton selected event
	 */
	private void selectCatButton(Button selected) {

		Button[] buttons = { boxCatBtn, cryingCatBtn, surprisedCatBtn, sleepingCatBtn };

		for (Button button : buttons) {
			button.getStyleClass().remove("selected");
		}

		if (selected != null) {
			selected.getStyleClass().add("selected");
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}
