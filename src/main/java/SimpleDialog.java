// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.scene.control.Alert;

public abstract class SimpleDialog extends Alert {

    protected SimpleDialog(AlertType alertType, String headerText) {
        super(alertType);
        setHeaderText(headerText);
        setContentText(headerText);
    }
}
