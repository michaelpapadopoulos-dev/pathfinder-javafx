// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.event.Event;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public abstract class ConnectionDialog extends Alert {
    protected final TextField nameField = new TextField();
    protected final TextField timeField = new TextField();

    protected ConnectionDialog(AlertType alertType) {
        super(alertType);
        setTitle("Connection");
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setVgap(10);
        grid.setHgap(10);
        grid.addRow(0, new Label("Name:"), nameField);
        grid.addRow(1, new Label("Time:"), timeField);
        getDialogPane().setContent(grid);
    }

    protected abstract void configure();

    public String getName() {
        return nameField.getText().strip();
    }

    public int getTime() {
        return Integer.parseInt(timeField.getText());
    }

    protected void nameValidationHandler(Event event) {
        if (getName().isBlank()) {
            ErrorDialog error = new ErrorDialog("Name must not be blank!");
            error.showAndWait();
            event.consume();
        }
    }

    protected void timeValidationHandler(Event event) {
        int time;
        try {
            time = getTime();
        } catch (NumberFormatException e) {
            ErrorDialog error = new ErrorDialog("Time must be an integer!");
            error.showAndWait();
            event.consume();
            return;
        }
        if (time < 0) {
            ErrorDialog error = new ErrorDialog("Time must be a positive integer!");
            error.showAndWait();
            event.consume();
        }
    }
}
