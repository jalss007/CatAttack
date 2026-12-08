package application;

/**
 * This class represents a cat tower with all its functions and properties
 * 
 * @author Jose Lopez & Helen Le
 */
public class Cat extends GameObject {
	// attack variables
	private int attackPower;
	private int attackSpeed;
	private int attackRange;

	private String attackType;

	private double cooldownTimer = 0;

	// shop relevant
	private int cost;
	private boolean owned;
	private int upgradeCost;

	public Cat(int x, int y, int attackPower, int attackSpeed, int attackRange, String attackType, int cost,
			boolean owned, int upgradeCost) {
		super(x, y);
		this.attackPower = attackPower;
		this.attackSpeed = attackSpeed;
		this.attackRange = attackRange;
		this.attackType = attackType;
		this.cost = cost;
		this.owned = owned;
		this.upgradeCost = upgradeCost;
	}

	/**
	 * Checks for enemies in range and attacks according to cooldown.
	 * 
	 * @param activeEnemies
	 * @param deltaTime
	 * @return enemy
	 */
	public DogLovers attack(Iterable<DogLovers> activeEnemies, double deltaTime) {
		if (!owned) {
			return null;
		}

		if (cooldownTimer > 0) {
			cooldownTimer -= deltaTime;
			return null;
		}
		for (DogLovers enemy : activeEnemies) {
			if (!enemy.isAlive()) {
				continue;
			}
			double distance = Math.hypot(enemy.getX() - getX(), enemy.getY() - getY());
			if (distance <= attackRange) {
				enemy.damageTaken(attackPower);
				cooldownTimer = Math.max(0.2, 1.5 - (attackSpeed * 0.03));
				return enemy;
			}
		}
		return null;
	}

	/**
	 * removes cat from the game and returns the player money
	 */
	public void deleteCat() {
		// send cat off screen
		this.reset();
		owned = false;

		CatShop.earn(cost);
	}

	/**
	 * upgrades the cat's attack/speed/range by 50% adds 5 to the upgrade cost
	 */
	public void upgradeCat() {
		// upgrades
		attackPower += (attackPower * 0.5);
		attackSpeed += (attackSpeed * 0.5);
		attackRange += (attackRange * 0.5);
		upgradeCost += 5;
		CatShop.spend(upgradeCost);
	}

	/**
	 * Subtracts the cat's cost from the player's funds and allows the cat to be
	 */
	public void buyCat() {
		CatShop.spend(cost);
		owned = true;
	}

	/**
	 * @return the attackPower
	 */
	public int getAttackPower() {
		return attackPower;
	}

	/**
	 * @return the attackSpeed
	 */
	public int getAttackSpeed() {
		return attackSpeed;
	}

	/**
	 * @return the attackRange
	 */
	public int getAttackRange() {
		return attackRange;
	}

	/**
	 * @return the attackType
	 */
	public String getAttackType() {
		return attackType;
	}

	/**
	 * @return the cost
	 */
	public int getCost() {
		return cost;
	}

	/**
	 * @return the owned
	 */
	public boolean isOwned() {
		return owned;
	}

	/**
	 * @return the upgradeCost
	 */
	public int getUpgradeCost() {
		return upgradeCost;
	}
}
