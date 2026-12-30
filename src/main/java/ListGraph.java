// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import java.util.*;

public class ListGraph<T> implements Graph<T> {
    private final Map<T, Set<Edge<T>>> listGraph = new HashMap<>();

    @Override
    public void add(T node) {
        listGraph.putIfAbsent(node, new HashSet<>());
    }

    @Override
    public void connect(T node1, T node2, String name, int weight) {
        throwIfNoSuchElement(node1);
        throwIfNoSuchElement(node2);
        if (node1.equals(node2)) {        // loops not allowed
            return;
        }
        createEdge(node1, node2, name, weight);
        createEdge(node2, node1, name, weight);
    }

    private void createEdge(T from, T to, String name, int weight) {
        Edge<T> newEdge = new Edge<>(name, weight, to);
        var edges = listGraph.get(from);
        if (edges.contains(newEdge)) {
            throw new IllegalStateException("Connection already exists between " + from + " and " + to);
        }
        edges.add(newEdge);
    }

    @Override
    public void setConnectionWeight(T node1, T node2, int weight) {
        setConnectionWeightOneWay(node1, node2, weight);
        setConnectionWeightOneWay(node2, node1, weight);
    }

    private void setConnectionWeightOneWay(T node1, T node2, int weight) {
        Edge<T> edge = getEdgeBetween(node1, node2);
        if (edge == null) {
            throw new NoSuchElementException("No existing edge between " + node1 + " and " + node2);
        }
        edge.setWeight(weight);
    }

    @Override
    public Set<T> getNodes() {
        return Collections.unmodifiableSet(listGraph.keySet());
    }

    @Override
    public Collection<Edge<T>> getEdgesFrom(T node) {
        throwIfNoSuchElement(node);
        return Collections.unmodifiableSet(listGraph.get(node));
    }

    @Override
    public Edge<T> getEdgeBetween(T node1, T node2) {
        throwIfNoSuchElement(node1);
        throwIfNoSuchElement(node2);

        var edges = listGraph.get(node1);

        for (Edge<T> edge : edges) {
            if (edge.getDestination().equals(node2)) {
                return edge;
            }
        }
        return null;
    }

    @Override
    public void disconnect(T node1, T node2) {
        removeEdge(node1, node2);
        removeEdge(node2, node1);
    }

    private void removeEdge(T from, T to) {
        Edge<T> edge = getEdgeBetween(from, to);

        if (edge == null) {
            throw new IllegalStateException("No edge between " + from + " and " + to);
        }

        listGraph.get(from).remove(edge);
    }

    @Override
    public void remove(T node) {
        throwIfNoSuchElement(node);

        // first remove all edges leading to the node
        var edges = listGraph.get(node);
        for (Edge<T> edge : edges) {
            T destination = edge.getDestination();
            removeEdge(destination, node);
        }

        listGraph.remove(node);
    }

    @Override
    public boolean pathExists(T from, T to) {
        if (!listGraph.containsKey(from) || !listGraph.containsKey(to)) {
            return false;
        }
        Set<T> visited = new HashSet<>();
        depthFirstVisitAll(from, visited);
        return visited.contains(to);
    }

    // recursively populates a set of all nodes that can be reached from 'from'
    private void depthFirstVisitAll(T current, Set<T> visited) {
        visited.add(current);
        var edges = listGraph.get(current);
        for (Edge<T> edge : edges) {
            T next = edge.getDestination();
            if (!visited.contains(next)) {
                depthFirstVisitAll(next, visited);
            }
        }
    }

    @Override
    public List<Edge<T>> getPath(T from, T to) {
        Map<T,T> connections = new HashMap<>();
        depthFirstGetConnections(from, connections);
        if (!connections.containsKey(to)) {
            return null;
        }
        LinkedList<Edge<T>> path = new LinkedList<>();
        gatherPath(from, to, connections, path);
        return path;
    }

    /* recursively populates a map of (node -> node) pairs;
    the first pair is (next -> from), i.e. the keys are actually destination nodes
    reachable from a previous node; all reachable nodes from 'from' should
    end up as keys in the map
     */
    private void depthFirstGetConnections(T from, Map<T,T> connections) {
        var edges = listGraph.get(from);
        for (Edge<T> edge : edges) {
            T next = edge.getDestination();
            if (!connections.containsKey(next)) {
                connections.put(next, from);
                depthFirstGetConnections(next, connections);
            }
        }
    }

    /* reconstructs a path of edges recursively from 'to' until 'from' is reached,
    using the map from depthFirstGetConnections
     */
    private void gatherPath(T from, T to, Map<T,T> connections, LinkedList<Edge<T>> path) {
        T previous = connections.get(to);
        Edge<T> edge = getEdgeBetween(previous, to);
        path.addFirst(edge);
        if (!previous.equals(from)) {
            gatherPath(from, previous, connections, path);
        }
    }

    private void throwIfNoSuchElement(T node) {
        if (!listGraph.containsKey(node)) {
            throw new NoSuchElementException("No such element in list graph: " + node);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<T, Set<Edge<T>>> tsetEntry : listGraph.entrySet()) {
            sb.append(tsetEntry.toString()).append("\n");
        }
        return sb.toString();
    }
}
