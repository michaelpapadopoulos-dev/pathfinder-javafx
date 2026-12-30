// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.util.List;


public class PathDialog extends Alert {

    public PathDialog(List<Edge<GraphNode>> path) {
        super(AlertType.INFORMATION);

        TextArea textArea = new TextArea(buildString(path));
        textArea.setPadding(new Insets(10));

        getDialogPane().setContent(textArea);
    }

    private String buildString(List<Edge<GraphNode>> path) {
        int totalTime = 0;
        StringBuilder sb = new StringBuilder();
        for (Edge<GraphNode> edge : path) {
            totalTime += edge.getWeight();
            sb.append(edge).append("\n");
        }
        sb.append("Total ").append(totalTime);
        return sb.toString();
    }
}
