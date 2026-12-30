// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import java.util.Objects;

public class Edge<T> {
    private final String name;
    private int weight;
    private final T destination;

    public Edge(String name, int weight, T destination) {
        this.name = name;
        setWeight(weight);
        this.destination = destination;
    }

    public String getName() {
        return name;
    }

    public T getDestination() {
        return destination;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight must not be negative.");
        }
        this.weight = weight;
    }

    @Override
    public String toString() {
        return String.format("to %s by %s takes %s", destination, name, weight);
    }

    // NB! edges with the same destination but with different origins are considered
    // equal in this implementation
    @Override
    public boolean equals(Object o) {
        if (o instanceof Edge e) {
            return Objects.equals(this.destination, e.destination);
        }
        return false;
    }

    @Override
    public int hashCode() {

        return Objects.hash(destination);
    }
}
