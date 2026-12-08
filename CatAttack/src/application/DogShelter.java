package application;
/**
 * This class represents the player's base which loses health if enemies (dogLovers) get past the
 * towers (cats)
 * 
 * @authors Jose and Helen
 */
public class DogShelter extends GameObject{
	private boolean alive;
	private int health = 200;
	private int maxHealth = 200;
	
	public DogShelter(boolean alive, int health, int x, int y) {
		super(x, y);
		this.alive = alive;
		this.health = health;
	}
	
	/**
	 * subtracts the attack power from the base
	 */
	public void loseHealth(int damage) {
		health -= damage;
		if(health <= 0) {
			alive = false;
		}
	}

	/**
	 * @return the health
	 */
	public int getHealth() {
		return health;
	}
	
	/**
	 * Resets health for new game
	 */
	public void resetHealth() {
	    health = maxHealth;
	}
	
	/**
	 * @return the maxHealth
	 */
	public int getMaxHealth() {
	    return maxHealth;
	}
	
}
