// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Objects;

public class GraphNode extends Circle {
    private final String name;
    private boolean selected;

    public GraphNode(String name, double x, double y) {
        super(x, y, 12, Color.BLUE);
        this.name = name;
        setId(name);
    }

    public void select() {
        setFill(Color.RED);
        selected = true;
    }

    public void deselect() {
        setFill(Color.BLUE);
        selected = false;
    }

    public boolean isSelected() {
        return selected;
    }

    @Override
    public boolean equals(Object other) {
        if (other instanceof GraphNode graphNode) {
            return Objects.equals(this.name, graphNode.name);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
