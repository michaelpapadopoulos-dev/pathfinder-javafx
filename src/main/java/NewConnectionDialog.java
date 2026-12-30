// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;

public class NewConnectionDialog extends ConnectionDialog {

    public NewConnectionDialog() {
        super(AlertType.CONFIRMATION);
        configure();
    }

    @Override
    protected void configure() {
        Node okButton = getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, this::inputValidationHandler);
    }

    private void inputValidationHandler(ActionEvent event) {
        nameValidationHandler(event);
        if (!event.isConsumed()) {
            timeValidationHandler(event);
        }
    }
}
