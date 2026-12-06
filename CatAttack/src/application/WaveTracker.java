package application;

import edu.princeton.cs.algs4.Queue;

/**
 * This class starts/ends waves and updates active enemies and player
 * money accordingly.
 * 
 * @author Helen Le, Jose Lopez
 */
public class WaveTracker {
	private int timer;
	private int waveCount;
	private boolean timerRunning;
	
	private int enemiesToSpawn;
	private int spawnDelayTicks;
	private int ticksSinceLastSpawn;
	
	private final Queue<DogLovers> activeEnemies;
	private Queue<Integer> currentRoute;
	
	private final GameMap gameMap;
	private final PathFinder pathFinder;
	private final double DELTA = 1.0;
	
	/**
	 * @param timer
	 * @param waveCount
	 * @param timerRunning
	 * @param enemiesToSpawn
	 * @param spawnDelayTicks
	 * @param ticksSinceLastSpawn
	 * @param activeEnemies
	 * @param currentRoute
	 * @param gameMap
	 * @param pathFinder
	 */
	public WaveTracker(int timer, int waveCount, GameMap gameMap,PathFinder pathFinder){
		this.timer = timer;
		this.waveCount = waveCount;
		this.timerRunning = false;
		this.activeEnemies = new Queue<>();
		this.currentRoute = new Queue<>();
		this.gameMap = gameMap;
		this.pathFinder = pathFinder;
	}

	public void startTimer() {
		this.timerRunning = true;
	}
	
	public void stopTimer() {
		this.timerRunning = false;
	}
	
	public void resetTimer() {
		this.timer = 0;
		this.ticksSinceLastSpawn = 0;
	}
	
	/**
	 * Starts next wave, queueing enemies, toggling crosswalks and recalculating Dijkstra
	 * shortest path accordingly.
	 */
	public void addWave() {
		waveCount++;
		resetTimer();
		startTimer();
		
		//Toggle crosswalks
		gameMap.updateCrosswalksForRound(waveCount, pathFinder);
		currentRoute = pathFinder.findShortestPath(gameMap, 
				gameMap.getSpawnVertex(), gameMap.getShelterVertex());
		
		//scaling enemies per wave
		enemiesToSpawn = 4 + (waveCount * 2);
		spawnDelayTicks = Math.max(15, 60 - (waveCount * 3));
		ticksSinceLastSpawn = spawnDelayTicks;
	}
	
	public void update(DogShelter shelter) {
		if (!timerRunning) {
			return;
		}
		
		timer++;
		ticksSinceLastSpawn++;
		
		//spawn next enemy incrementally
		if (enemiesToSpawn > 0 && ticksSinceLastSpawn >= spawnDelayTicks) {
			spawnEnemy();
			enemiesToSpawn--;
			ticksSinceLastSpawn = 0;
		}
		
		//moving enemies
		int currentCount = activeEnemies.size();
		for (int i = 0; i < currentCount; i++) {
			DogLovers enemy = activeEnemies.dequeue();
			if (!enemy.isAlive() && !enemy.hasReachedBase()) {
				CatShop.earn(10); //earn 10 when enemy is killed
			} else {
				enemy.updateMovement(gameMap, shelter, DELTA);
				if(enemy.isAlive()) {
					activeEnemies.enqueue(enemy);
				}
			}
		}
		if (enemiesToSpawn == 0 && activeEnemies.isEmpty()) {
			stopTimer();
			CatShop.earn(25 + (waveCount * 5)); //money for completing a round
		}
	}
	
	private void spawnEnemy() {
		//spawn at start
		int spawnVertex = gameMap.getSpawnVertex();
		int startX = (int) gameMap.getX(spawnVertex);
		int startY = (int) gameMap.getY(spawnVertex);
		
		//spawn with health and stats
		int health = 50 + (waveCount * 10);
		int attackPower = 10 + (waveCount * 2);
		int speed = 2;
		
		DogLovers enemy = new DogLovers(true, health, attackPower, speed, startX, startY);
		enemy.setRoute(currentRoute, gameMap);
		activeEnemies.enqueue(enemy);
	}
	
	public int getTimer() {
        return timer;
    }

    public int getWaveCount() {
        return waveCount;
    }

    public boolean isTimerRunning() {
        return timerRunning;
    }

    public Iterable<DogLovers> getActiveEnemies() {
        return activeEnemies;
    }

    public Iterable<Integer> getCurrentRoute() {
        return currentRoute;
    }
}
