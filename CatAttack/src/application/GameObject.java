package application;

/**
 * Class used for shared functionality across our game objects. 
 * 
 * @author Jose Lopez & Helen Le
 */
public class GameObject {
	//current placement variables
	private double x;
	private double y;
	
	//starting placement
	private double originalX = x;
	private double originalY = y;
	
	public GameObject(double x, double y) {
		this.x = x;
		this.y = y;
		
		this.originalX = x;
		this.originalY = y;
	}

	@Override
	public String toString() {
		return "GameObject [x=" + x + ", y=" + y + "]";
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}
	
	//resets object placement
	public void reset() {
		x = originalX;
		y = originalY;
	}
	
	public void move(double xChange, double yChange) {
		x += xChange;
		y += yChange;
	}
}
