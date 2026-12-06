package application;

import edu.princeton.cs.algs4.Bag;
import javafx.scene.input.MouseEvent;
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
	
	//backend stuff
	private GameMap gameMap;
	private PathFinder pathFinder;
	private WaveTracker waveTracker;
	private DogShelter shelter;
	private CatShop shop;
	private Bag<Cat> placedCats;
	private Line[] crosswalkLines;
	private Image dogLoverSprite;
	
	//buttons and game fields
	@FXML private Pane rootPane;
    @FXML private Pane mapPane;
    @FXML private Label moneyLabel;
    @FXML private Label waveLabel;
    @FXML private Label healthLabel;
    @FXML private Button startWaveBtn;
    @FXML private Button cryingCatBtn;
    @FXML private Button boxCatBtn;
    @FXML private Button surprisedCatBtn;
    @FXML private Button sleepingCatBtn;
    
    //drag and drop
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
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	@FXML public void initialize() {
		gameMap = new GameMap();
		pathFinder = new PathFinder();
		waveTracker = new WaveTracker(0, 0, gameMap, pathFinder);
		shelter = new DogShelter(true, 100, (int) gameMap.getX(GameMap.SHELTER),(int) gameMap.getY(GameMap.SHELTER));
		shop = new CatShop(600);
		placedCats = new Bag<>();
		
		dogLoverSprite = new Image(getClass().getResourceAsStream("/application/enemySprites/DogLover/Office_Character_1_01.png"));
		
		drawCrosswalkIndicators();
		startGameLoop();
	}
	
	@FXML private void handleCatDragStart(MouseEvent event) {
    	Object source = event.getSource();
    	
    	if (source == boxCatBtn) {
    		draggedCatType = "BoxCat";
    		draggedCatSpritePath = "/application/towerSprites/BoxCat/Box3_01.png";
    		draggedCatCost = 200;
            draggedCatRange = 140;
    	}else if (source == cryingCatBtn) {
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
    
    @FXML private void handleCatDragging(MouseEvent event) {
    	if (dragPreviewView != null) {
    		updateDragPosition(event.getSceneX(), event.getSceneY());
    	}
    }
    
    @FXML private void handleCatDragRelease(MouseEvent event) {
    	if (dragPreviewView == null) {
    		return;
    	}
    	rootPane.getChildren().remove(dragPreviewView);
    	dragPreviewView = null;
    	
    	Point2D dropPoint = mapPane.sceneToLocal(event.getSceneX(), event.getSceneY());
    	
    	if (mapPane.contains(dropPoint) && CatShop.spend(draggedCatCost)) {
    		int x = (int) dropPoint.getX();
    		int y = (int) dropPoint.getY();
    		
    		Cat newCat = new Cat(x,y,20,30,draggedCatRange,draggedCatType,draggedCatCost,true,100);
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
    
    @FXML private void handleStartWave() {
    	//TODO
    }
    
    private void drawCrosswalkIndicators() {
    	//TODO
    }
    
    private void updateCrosswalkVisuals() {
    	//TODO
    }
    
    private void startGameLoop() {
    	//TODO
    }
    
    public static void main(String[] args) {
		launch(args);
	}
}
