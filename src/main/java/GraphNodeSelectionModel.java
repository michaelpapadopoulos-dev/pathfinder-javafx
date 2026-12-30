// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

class GraphNodeSelectionModel {
    private GraphNode fromNode;
    private GraphNode toNode;

    GraphNodeSelectionModel() {
    }

    public void offer(GraphNode graphNode) {
        if (fromNode == null) {
            graphNode.select();
            fromNode = graphNode;
        } else if (toNode == null) {
            graphNode.select();
            toNode = graphNode;
        } // else (both nodes are occupied) do nothing
    }

    // assumes the graphNode passed is selected
    public void remove(GraphNode graphNode) {
        if (toNode == graphNode) {
            toNode.deselect();
            toNode = null;
        } else {     // if the from-node is removed, the old to-node becomes the new from-node
            fromNode.deselect();
            fromNode = toNode;
            toNode = null;
        }
    }

    public void clear() {
        if (fromNode != null) {
            fromNode.deselect();
        }
        if (toNode != null) {
            toNode.deselect();
        }
        fromNode = toNode = null;
    }

    public boolean isFull() {
        return fromNode != null && toNode != null;
    }

    public GraphNode getFromNode() {
        return fromNode;
    }

    public GraphNode getToNode() {
        return toNode;
    }
}
