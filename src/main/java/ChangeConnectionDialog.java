// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;

public class ChangeConnectionDialog extends ConnectionDialog {
    private final Edge<GraphNode> connection;

    public ChangeConnectionDialog(Edge<GraphNode> connection) {
        super(AlertType.CONFIRMATION);
        this.connection = connection;
        configure();
    }

    @Override
    protected void configure() {
        nameField.setText(connection.getName());
        nameField.setEditable(false);

        Node okButton = getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, this::timeValidationHandler);
    }
}
