package application;

/**
 * Contains functionality for in game cat shop menu
 * 
 * @author Helen Le, Jose Lopez
 */
public class CatShop {

	private static int moneyOwned;

	public CatShop(int startingMoney) {
		moneyOwned = startingMoney;
	}

	/**
	 * Spends a certain inputed amount
	 * 
	 * @param cost input
	 * @return if theres enough money
	 */
	public static boolean spend(int cost) {
		if (cost > moneyOwned || cost < 0) {
			return false;
		}

		moneyOwned -= cost;
		return true;
	}

	/**
	 * Earns back specified amount inputed
	 * 
	 * @param amount earned
	 */
	public static void earn(int amount) {
		if (amount > 0) {
			moneyOwned += amount;
		}
	}

	public static int getMoneyOwned() {
		return moneyOwned;
	}

	/**
	 * Buys a cat instance
	 * 
	 * @param cost of cat
	 */
	public void buyCat(int cost) {
		moneyOwned -= cost;
	}

	/**
	 * Sells instance of cat placed
	 * 
	 * @param cost reimbursed
	 */
	public void sellCat(int cost) {
		moneyOwned += cost;
	}

	/**
	 * Upgrades cat stats
	 * 
	 * @param cost of upgrade
	 */
	public void upgradeCat(int cost) {
		moneyOwned -= cost;
	}

}
