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

    public static boolean spend(int cost) {
        if (cost > moneyOwned || cost < 0) {
            return false;
        }

        moneyOwned -= cost;
        return true;
    }

    public static void earn(int amount) {
        if (amount > 0) {
            moneyOwned += amount;
        }
    }

    public static int getMoneyOwned() {
        return moneyOwned;
    }
	
	public void buyCat(int cost) {
		moneyOwned -= cost;
	}
	
	public void sellCat(int cost) {
		moneyOwned += cost;
	}
	
	public void upgradeCat(int cost) {
		moneyOwned -= cost;
	}
	
}
