// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;


public class NameDialog extends Alert {
    private final TextField nameField = new TextField();
    private final Pane pane;         // needs this for name validation

    public NameDialog(Pane pane) {
        super(AlertType.CONFIRMATION);
        this.pane = pane;

        setTitle("Name");
        setHeaderText(null);

        HBox hbox = new HBox();
        hbox.setSpacing(10);
        hbox.setAlignment(Pos.CENTER);
        hbox.getChildren().addAll(new Label("Name of place:"), nameField);

        DialogPane dialogPane = getDialogPane();
        dialogPane.setContent(hbox);
        Node okButton = dialogPane.lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, this::nameValidationHandler);
    }

    public String getName() {
        return nameField.getText().strip();
    }

    public void requestNameFieldFocus() {
        nameField.requestFocus();
    }

    // ListGraph does not warn when two equally named nodes are added, so we need to check for that here
    private void nameValidationHandler(Event event) {
        String name = getName();
        if (name.isBlank()) {
            ErrorDialog error = new ErrorDialog("Name must not be blank!");
            error.showAndWait();
            event.consume();
        } else if (pane.getChildren().stream().anyMatch(node -> node.getId().equals(name))) {
            ErrorDialog error = new ErrorDialog("There already exists a place with the name \"" + name + "\"");
            error.showAndWait();
            event.consume();
        }
    }
}
