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

    public int getMoneyOwned() {
        return moneyOwned;
    }
	
	public void buyCat() {
		//TODO 
	}
	
	public void sellCat() {
		//TODO
	}
	
	public void upgradeCat() {
		//TODO
	}
	
}
