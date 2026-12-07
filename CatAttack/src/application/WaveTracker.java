package application;

import edu.princeton.cs.algs4.Queue;

/**
 * This class starts/ends waves and updates active enemies and player money
 * accordingly.
 * 
 * @author Helen Le, Jose Lopez
 */
public class WaveTracker {
	private int timer;
	private int waveCount;
	private boolean timerRunning;

	private double enemiesToSpawn;
	private double spawnDelayTicks;
	private double ticksSinceLastSpawn;

	private final Queue<DogLovers> activeEnemies;
	private Queue<Integer> currentRoute;

	private final GameMap gameMap;
	private final PathFinder pathFinder;

	// Enemy sprites and titles.
	private int enemySpawnCount = 0;
	private final String[] enemyNames = { 
			"Cat Disliker", 
			"Cat Hater", 
			"Dog Adorer", 
			"Dog Enthusiast", 
			"Dog Larper",
			"Dog Lover", 
			"Ultimate Dog Lover" };

	private final String[] enemySprites = { 
			"/application/enemySprites/catDisliker.png",
			"/application/enemySprites/catHater.png", 
			"/application/enemySprites/dogAdorer.png",
			"/application/enemySprites/dogEnthusiast.png", 
			"/application/enemySprites/dogLarper.png",
			"/application/enemySprites/dogLover.png",
			"/application/enemySprites/ultimateDogLover.png" };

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
	public WaveTracker(int timer, int waveCount, GameMap gameMap, PathFinder pathFinder) {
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
	 * Starts next wave, queueing enemies, toggling crosswalks and recalculating
	 * Dijkstra shortest path accordingly.
	 */
	public void addWave() {
	    waveCount++;
	    resetTimer();
	    startTimer();

	    // Toggle crosswalks
	    gameMap.updateCrosswalksForRound(waveCount, pathFinder);

	    currentRoute = pathFinder.findShortestPath(
	        gameMap,
	        gameMap.getSpawnVertex(),
	        gameMap.getShelterVertex()
	    );
	    System.out.println("Wave " + waveCount + " route: " + currentRoute);
	    
	    // scaling enemies per wave
	    enemiesToSpawn = 4 + (waveCount * 2);
	    spawnDelayTicks = Math.max(0.5, 2.0 - (waveCount * 0.15));
	    ticksSinceLastSpawn = spawnDelayTicks;
	}

	public void update(DogShelter shelter, double deltaTime) {

		if (!timerRunning) {
			return;
		}

		timer += deltaTime;
		ticksSinceLastSpawn += deltaTime;

		// Spawn enemies at intervals.
		if (enemiesToSpawn > 0 && ticksSinceLastSpawn >= spawnDelayTicks) {

			spawnEnemy();

			enemiesToSpawn--;

			ticksSinceLastSpawn = 0;
		}

		// Update active enemies.
		int currentCount = activeEnemies.size();

		for (int i = 0; i < currentCount; i++) {

			DogLovers enemy = activeEnemies.dequeue();

			// Reward the player if a tower killed the enemy.
			if (!enemy.isAlive() && !enemy.hasReachedBase()) {

				CatShop.earn(10);

			} else {

				enemy.updateMovement(gameMap, shelter, deltaTime);

				if (enemy.isAlive()) {
					activeEnemies.enqueue(enemy);
				}
			}
		}

		// End wave when all enemies have spawned and are gone.
		if (enemiesToSpawn == 0 && activeEnemies.isEmpty()) {

			stopTimer();

			CatShop.earn(25 + (waveCount * 5));

			System.out.println("Wave " + waveCount + " completed!");
		}
	}

	private void spawnEnemy() {

		int spawnVertex = gameMap.getSpawnVertex();

		int startX = (int) gameMap.getX(spawnVertex);
		int startY = (int) gameMap.getY(spawnVertex);

		int health = 50 + (waveCount * 10);
		int attackPower = 10 + (waveCount * 2);
		int speed = 80;

		// Select enemy sprite and name.
		int type = enemySpawnCount % enemySprites.length;
		enemySpawnCount++;

		DogLovers enemy = new DogLovers(true, health, attackPower, speed, startX, startY);

		// Assign enemy information.
		enemy.setEnemyName(enemyNames[type]);
		enemy.setSpritePath(enemySprites[type]);

		// Assign movement route.
		enemy.setRoute(currentRoute, gameMap);

		// Add enemy to active queue.
		activeEnemies.enqueue(enemy);

		System.out.println("SPAWNED: " + enemy.getEnemyName() + " | HP: " + enemy.getHealth());
	}

	public double getTimer() {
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
