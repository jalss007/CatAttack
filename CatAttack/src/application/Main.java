package application;

import java.awt.event.MouseEvent;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
/**
 * Main application environment where this tower game is run
 * 
 * @author Helen Le & Jose Lopez
 */
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

public class Main extends Application {
	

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
    
    @FXML private void catDragStart(MouseEvent event) {
    	Object source = event.getSource();
    	
    	if (source == boxCatBtn) {
    		draggedCatType = "BoxCat";
    		draggedCatSpritePath = "/application/towerSprites/BoxCat/Box3_01.png";
    		draggedCatCost = 200;
            draggedCatRange = 140;
    	}
    	
////    	if (CatShop.getMoneyOwned() < draggedCatCost) { TODO
//    		draggedCatType = null;
//    		return;
//    	}
    }
    
    @FXML private void catDragging(MouseEvent event) {
    	if (dragPreviewView == null) {
    		return;
    	}
//    	updateDragPreviewPosition(event.getSceneX(), event.getSceneY()); TODO
    }
    
    
	@Override
	public void start(Stage primaryStage) {
		try {
			Parent root = FXMLLoader.load(getClass().getResource("/Main.fxml"));
			Scene scene = new Scene(root, 1024, 768);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.setResizable(false);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
