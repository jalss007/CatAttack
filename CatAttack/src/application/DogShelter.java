package application;
/**
 * This class represents the player's base which loses health if enemies (dogLovers) get past the
 * towers (cats)
 * 
 * @authors Jose and Helen
 */
public class DogShelter extends GameObject{
	private boolean alive;
	private int health;
	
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
	
}
