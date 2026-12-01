package application;

import java.util.ArrayList;
import java.util.List;

import edu.princeton.cs.algs4.DijkstraSP;
import edu.princeton.cs.algs4.DirectedEdge;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;

/**
 * Calculates shortest paths through the city map
 * using Dijkstra's shortest-path algorithm.
 * 
 * @author Helen Le & Jose Lopez
 */
public class PathFinder {

    /**
     * Builds a graph using permanent roads and currently open crosswalks.
     */
    private EdgeWeightedDigraph buildGraph(GameMap map) {

        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(map.getNumberOfVertices());

        // Add permanent roads
        for (DirectedEdge road : map.getRoads()) {
            graph.addEdge(road);
        }

        // Add only open crosswalks
        for (Crosswalk crossing : map.getCrosswalks()) {

            if (crossing.isOpen()) {
                int from = crossing.getFromVertex();
                int to = crossing.getToVertex();
                double weight = crossing.getWeight();

                graph.addEdge(
                    new DirectedEdge(from, to, weight)
                );

            }
        }
        return graph;
    }

    /**
     * Returns the shortest route as an ordered list
     * of intersection IDs.
     */
    public List<Integer> findShortestPath(GameMap map, int start, int destination) {
    		if (start < 0 || start >= map.getNumberOfVertices() || destination < 0 || destination >= map.getNumberOfVertices()) {
            throw new IllegalArgumentException(
                "Invalid intersection ID"
            );
        }
        EdgeWeightedDigraph graph = buildGraph(map);

        // Run Dijkstra from the starting intersection
        DijkstraSP dijkstra = new DijkstraSP(graph, start);

        // Check if a route exists
        if (!dijkstra.hasPathTo(destination)) {
            return new ArrayList<>();
        }

        List<Integer> route = new ArrayList<>();

        // Include the starting vertex
        route.add(start);

        // Get the edges in the shortest path
        Iterable<DirectedEdge> path =
            dijkstra.pathTo(destination);

        for (DirectedEdge edge : path) {
            route.add(edge.to());
        }

        return route;
    }
}
