// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

public class ShowConnectionDialog extends ConnectionDialog {
    private final Edge<GraphNode> connection;

    public ShowConnectionDialog(Edge<GraphNode> connection) {
        super(AlertType.INFORMATION);
        this.connection = connection;
        configure();
    }

    @Override
    protected void configure() {
        nameField.setText(connection.getName());
        nameField.setEditable(false);
        timeField.setText("" + connection.getWeight());
        timeField.setEditable(false);
    }
}
