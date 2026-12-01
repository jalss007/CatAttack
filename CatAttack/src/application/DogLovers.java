package application;

/**
 * Contains properties and methods of enemy units as DogLovers
 * 
 * @author Jose Lopez & Helen Le
 */
public class DogLovers extends GameObject{
	private boolean alive;
	private int health;
	private int attackPower;
	private int speed;
	
	public DogLovers(boolean alive, int health, int attackPower, int speed, int x, int y) {
		super(x, y);
		this.alive = alive;
		this.health = health;
		this.attackPower = attackPower;
		this.speed = speed;
	}
	
	/**
	 * Timer for attacking over time
	 */
	private double tickInterval = 0; // TODO was Cat.getAttackSpeed();
	private double tickTimer = 0;
	private int damagePerTick = 0; // TODO was Cat.getAttackPower();
	
	public void damageTaken(int damage) {
		
		/**
		 * if (dist from cat <= cat.getRange()){
		 * 		
		 */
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
