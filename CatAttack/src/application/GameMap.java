package application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.princeton.cs.algs4.Bag;
import edu.princeton.cs.algs4.DirectedEdge;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.StdRandom;

/**
 * Stores the fixed city map, including intersections,
 * permanent roads, and changeable crosswalks.
 * 
 * @author Helen Le & Jose Lopez
 */
public class GameMap {

    // Example vertex IDs
    public static final int SPAWN = 0;
    public static final int SHELTER = 23;

    // Each row stores the X and Y screen coordinates.
    // These are PLACEHOLDER coordinates to be replaced
    // with coordinates from your actual FXML map.
    private final double[][] coordinates = {
        {140, -30},  // Vertex 0: Spawn
        {140, 200},  // Vertex 1
        {140, 325},  // Vertex 2
        {265, 325},  // Vertex 3
        {140, 440},  // Vertex 4
        {265, 440},  // Vertex 5
        {140, 565},  // Vertex 6
        {265, 565},  // Vertex 7
        {265, 200},  // Vertex 8
        {530, 200},  // Vertex 9
        {530, 325},  // Vertex 10
        {665, 200},  // Vertex 11
        {665, 325},  // Vertex 12
        {810, 200},  // Vertex 13
        {810, 325},  // Vertex 14
        {950, 200},  // Vertex 15
        {950, 325},  // Vertex 16
        {950, 440},  // Vertex 17
        {810, 440},  // Vertex 18
        {950, 565},  // Vertex 19
        {810, 565},  // Vertex 20
        {665, 440},  // Vertex 21
        {665, 565},  // Vertex 22
        {745, 565}   // Vertex 23: Shelter
    };

    private final Bag<DirectedEdge> roads = new Bag<>();
    private final Crosswalk[] crosswalks = new Crosswalk[11];
    private int crosswalkCount = 0;
    
    public GameMap() {

        // Permanent road connections
        addRoad(0, 1, 170);
        addRoad(2, 4, 115);
        addRoad(4, 6, 125);
        addRoad(3, 5, 115);
        addRoad(7, 22, 400);
        addRoad(22, 23, 80);
        addRoad(8, 9, 265);
        addRoad(3, 10, 265);
        addRoad(10, 12, 135);
        addRoad(11, 13, 145);
        addRoad(12, 14, 145);
        addRoad(13, 15, 140);
        addRoad(15, 16, 125);
        addRoad(14, 18, 115);
        addRoad(16, 17, 115);
        addRoad(17, 19, 125);
        addRoad(18, 20, 125);
        addRoad(18, 21, 145);
        addRoad(12, 21, 115);
        addRoad(21, 22, 125);
        addRoad(20, 23, 65);
        
        // Changeable crosswalk connections
        // TODO change some to false in some way later
        addCrosswalk(1, 2, 125, false);
        addCrosswalk(1, 8, 125, true);
        addCrosswalk(2, 3, 125, true);
        addCrosswalk(4, 5, 125, true);
        addCrosswalk(6, 7, 125, true);
        addCrosswalk(8, 3, 125, true);
        addCrosswalk(9, 10, 125, true);
        addCrosswalk(9, 11, 135, true);
        addCrosswalk(16, 14, 140, true);
        addCrosswalk(17, 18, 140, true);
        addCrosswalk(19, 20, 140, true);
    }

    /**
     * Adds a permanent road connection.
     */
    private void addRoad(int from, int to, double weight) {
        roads.add(new DirectedEdge(from, to, weight));
    }

    /**
     * Adds a crosswalk that can be opened or closed.
     */
    private void addCrosswalk(int from, int to, double weight, boolean open) {
        crosswalks[crosswalkCount++] = new Crosswalk(from, to, weight, open);
    }
    
    /**
     * Toggle crosswalks and do Dijkstra
     * @return
     */
    public void updateCrosswalksForRound(int round, PathFinder pathFinder) {
    	if (round % 3 != 0) {//toggles them every 3 rounds
    		return;
    	}
    	//randomly flips toggles two crosswalks and makes sure
    	//the base is still reachable, else flips different ones
    	for (int attempt = 0; attempt < 10; attempt++) {
    		int randVert1 = StdRandom.uniformInt(crosswalkCount);
    		int randVert2 = StdRandom.uniformInt(crosswalkCount);
    		
    		crosswalks[randVert1].setOpen(!crosswalks[randVert1].isOpen());
    		crosswalks[randVert2].setOpen(!crosswalks[randVert2].isOpen());
    		
    		Queue<Integer> testPath = pathFinder.findShortestPath(this, SPAWN, SHELTER);
    		if (!testPath.isEmpty()) {
    			return;
    		}
    		
    		//revert if blocked
    		crosswalks[randVert1].setOpen(!crosswalks[randVert1].isOpen());
    		crosswalks[randVert2].setOpen(!crosswalks[randVert2].isOpen());
    	}
    }

    public int getNumberOfVertices() {
        return coordinates.length;
    }

    public double getX(int vertex) {
        return coordinates[vertex][0];
    }

    public double getY(int vertex) {
        return coordinates[vertex][1];
    }

    public int getSpawnVertex() {
        return SPAWN;
    }

    public int getShelterVertex() {
        return SHELTER;
    }

    public Iterable<DirectedEdge> getRoads() {
        return roads;
    }

    public Crosswalk[] getCrosswalks() {
        return crosswalks;
    }
}
