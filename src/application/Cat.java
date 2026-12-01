package application;

/**
 * TODO
 * 
 * @author Jose Lopez & Helen Le
 */
public class Cat extends GameObject{
	//attack variables
	private static int attackPower;
	private static int attackSpeed;
	private int attackRange;

	private String attackType;
	
	//shop relevant
	private int cost;
	private boolean owned;
	private int upgradeCost;
	
	/**
	 * @param attackPower
	 * @param attackSpeed
	 * @param attackRange
	 * @param attackPowerGrowthRate
	 * @param attackSpeedGrowthRate
	 * @param attackRangeGrowthRate
	 * @param attackType
	 * @param cost
	 * @param owned
	 * @param upgradeCost
	 */
	public Cat(int attackPower, int attackSpeed, int attackRange, int attackPowerGrowthRate, int attackSpeedGrowthRate,
			int attackRangeGrowthRate, String attackType, int cost, boolean owned, int upgradeCost) {
		this.attackPower = attackPower;
		this.attackSpeed = attackSpeed;
		this.attackRange = attackRange;
		this.attackType = attackType;
		this.cost = cost;
		this.owned = owned;
		this.upgradeCost = upgradeCost;
	}
	
/**
 * removes cat from the game and returns the player money
 */
	public void deleteCat() {
		reset(); //sends cat off-screen
		owned = false;
		
		CatShop.earn(cost);		
	}
	
	/**
	 * upgrades the cat's attack/speed/range by 50%
	 * adds 5 to the upgrade cost
	 */
	public void upgradeCat() {
		//upgrades 
		attackPower += (attackPower*0.5);
		attackSpeed += (attackSpeed*0.5);
		attackRange += (attackRange*0.5);
		
		upgradeCost += 5; 
		CatShop.spend(upgradeCost); //TODO
	}
	
	/**
	 * Subtracts the cat's cost from the player's funds and allows the cat
	 * to be 
	 */
	public void buyCat() {
		CatShop.spend(cost);
		owned = true;
	}

	/**
	 * @return the attackPower
	 */
	public static int getAttackPower() {
		return attackPower;
	}

	/**
	 * @return the attackSpeed
	 */
	public static int getAttackSpeed() {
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
