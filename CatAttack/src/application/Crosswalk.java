package application;

/**
 * Represents a crosswalk connection between two intersections
 * 
 * @author Helen Le & Jose Lopez
 */
public class Crosswalk {

    private final int fromVertex;
    private final int toVertex;
    private final double weight;

    private boolean open;

    public Crosswalk(int fromVertex, int toVertex, double weight, boolean open) {
        this.fromVertex = fromVertex;
        this.toVertex = toVertex;
        this.weight = weight;
        this.open = open;
    }

    public int getFromVertex() {
        return fromVertex;
    }

    public int getToVertex() {
        return toVertex;
    }

    public double getWeight() {
        return weight;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }
}
