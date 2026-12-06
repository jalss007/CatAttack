package application;

import edu.princeton.cs.algs4.Queue;

/**
 * Contains properties and methods of enemy units as DogLovers
 * 
 * @author Jose Lopez & Helen Le
 */
public class DogLovers extends GameObject{
	private boolean alive;
	private boolean reachedBase;
	private int health;
	private int attackPower;
	private int speed;
	
	//state in path
	private Queue<Integer> route;
	private int targetVertex = -1;
	private double exactX;
	private double exactY;
	
	public DogLovers(boolean alive, int health, int attackPower, int speed, int x, int y) {
		super(x, y);
		this.alive = alive;
		this.reachedBase = false;
		this.health = health;
		this.attackPower = attackPower;
		this.speed = speed;
		this.exactX = x;
		this.exactY = y;
	}
	
	/**
	 * Gives access to Dijkstra route
	 */
	public void setRoute(Queue<Integer> sharedRoute, GameMap map) {
		this.route = new Queue<>();
		for (int vertex : sharedRoute) {
			this.route.enqueue(vertex);
		}
		
		if (!this.route.isEmpty()) {
			int startVertex = this.route.dequeue();
			this.exactX = map.getX(startVertex);
			this.exactY = map.getY(startVertex);
			move((double) Math.round(exactX) - getX(), (int) Math.round(exactY) - getY());
		}
		this.targetVertex = this.route.isEmpty() ? -1 : this.route.dequeue();
	}
	
	/**
	 * moves enemy along route
	 */
	public void updateMovement(GameMap map, DogShelter shelter) {
		if (!alive || targetVertex == -1) {
			return;
		}
		double targetX = map.getX(targetVertex);
		double targetY = map.getY(targetVertex);
		
		double dx = targetX - exactX;
		double dy = targetY - exactY;
		double distance = Math.hypot(dx,  dy);
		
		if (distance <= speed) {
			exactX = targetX;
			exactY = targetY;
			
			//reach base vs reach intersection
			if (route.isEmpty()) {
				targetVertex = -1;
				reachedBase = true;
				shelter.loseHealth(this.attackPower);
				this.alive = false;
			}else {
				targetVertex = route.dequeue();
			}
		}else {
			//move
			exactX += (dx/distance) * speed;
			exactY += (dy/distance) * speed;
		}
		
		move((double) Math.round(exactX) - getX(), (int) Math.round(exactY) - getY());
	}
	
	/**
	 * reduces health when hit by tower
	 * @param damage
	 */
	public void damageTaken(int damage) {
		if (!alive) {
			return;
		}
		health -= damage;
		if (health <= 0) {
			health = 0;
			alive = false;
		}
	}
	
	public boolean hasReachedBase() {
		return reachedBase;
	}
	/**
	 * @param alive the alive to set
	 */
	public void setAlive(boolean alive) {
		this.alive = alive;
	}

	/**
	 * @param health the health to set
	 */
	public void setHealth(int health) {
		this.health = health;
	}

	/**
	 * @param attackPower the attackPower to set
	 */
	public void setAttackPower(int attackPower) {
		this.attackPower = attackPower;
	}

	/**
	 * @param speed the speed to set
	 */
	public void setSpeed(int speed) {
		this.speed = speed;
	}

	/**
	 * @return the alive
	 */
	public boolean isAlive() {
		return alive;
	}

	/**
	 * @return the health
	 */
	public int getHealth() {
		return health;
	}

	/**
	 * @return the attackPower
	 */
	public int getAttackPower() {
		return attackPower;
	}

	/**
	 * @return the speed
	 */
	public int getSpeed() {
		return speed;
	}
	
}
