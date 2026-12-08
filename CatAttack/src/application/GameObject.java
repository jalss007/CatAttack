package application;

import javafx.scene.image.ImageView;

/**
 * Class used for shared functionality across our game objects.
 * 
 * @author Jose Lopez & Helen Le
 */
public class GameObject {
	// current placement variables
	private double x;
	private double y;

	// starting placement
	private double originalX = x;
	private double originalY = y;

	// access to sprite images
	private ImageView spriteView;

	public GameObject(double x, double y) {
		this.x = x;
		this.y = y;

		this.originalX = x;
		this.originalY = y;
	}

	public void setSpriteView(ImageView spriteView) {
		this.spriteView = spriteView;
		if (this.spriteView != null) {
			this.spriteView.setLayoutX(x);
			this.spriteView.setLayoutY(y);
		}
	}

	public ImageView getSpriteView() {
		return spriteView;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	// resets object placement
	public void reset() {
		x = originalX;
		y = originalY;
	}

	/**
	 * Moves game object by and inputed x and y coordinate
	 * 
	 * @param xChange horizontal change
	 * @param yChange vertical change
	 */
	public void move(double xChange, double yChange) {
		x += xChange;
		y += yChange;
		if (spriteView != null) {
			spriteView.setLayoutX(x);
			spriteView.setLayoutY(y);
		}
	}

	@Override
	public String toString() {
		return "GameObject [x=" + x + ", y=" + y + "]";
	}
}
