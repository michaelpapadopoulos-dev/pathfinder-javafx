// PathFinder, Stockholm University, Spring 2022
// Authors: Anders Rydberg and Michail Papadopoulos

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Optional;

public class PathFinder extends Application {
    private static final String DEFAULT_MAP_URL = "file:europa.gif";
    private static final String DEFAULT_IO_FILE_NAME = "europa.graph";

    private Stage stage;
    private Scene scene;

    private final MenuItem newMapItem = new MenuItem("New Map");
    private final MenuItem openItem = new MenuItem("Open");
    private final MenuItem saveItem = new MenuItem("Save");
    private final MenuItem saveImageItem = new MenuItem("Save Image");
    private final MenuItem exitItem = new MenuItem("Exit");

    private final Button findPathButton = new Button("Find Path");
    private final Button showConnectionButton = new Button("Show Connection");
    private final Button newPlaceButton = new Button("New Place");
    private final Button newConnectionButton = new Button("New Connection");
    private final Button changeConnectionButton = new Button("Change Connection");

    private final ImageView imageView = new ImageView();
    private final Group lineAndTextGroup = new Group();
    private final Pane mapPane = new Pane();

    private final GraphNodeSelectionModel graphNodeSelection = new GraphNodeSelectionModel();
    private final SimpleBooleanProperty unsavedChanges = new SimpleBooleanProperty(false);

    private ListGraph<GraphNode> listGraph = new ListGraph<>();

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        newMapItem.setId("menuNewMap");
        newMapItem.setOnAction(event -> {
            unsavedChangesFilter(event);      // MenuItem does not have an addEventFilter method
            if (!event.isConsumed())
                newMapHandler(event);
        });
        openItem.setId("menuOpenFile");
        openItem.setOnAction(event -> {
            unsavedChangesFilter(event);
            if (!event.isConsumed())
                openHandler(event);
        });
        saveItem.setId("menuSaveFile");
        saveItem.setOnAction(this::saveHandler);
        saveItem.disableProperty().bind(unsavedChanges.not());      // disable if there are no unsaved changes
        saveImageItem.setId("menuSaveImage");
        saveImageItem.setOnAction(this::saveImageHandler);
        exitItem.setId("menuExit");
        exitItem.setOnAction(event -> stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));

        Menu fileMenu = new Menu("File");
        fileMenu.setId("menuFile");
        fileMenu.getItems().addAll(newMapItem, openItem, saveItem, saveImageItem, exitItem);
        MenuBar menuBar = new MenuBar();
        menuBar.setId("menu");
        menuBar.getMenus().add(fileMenu);

        findPathButton.setId("btnFindPath");
        findPathButton.addEventFilter(ActionEvent.ACTION, this::graphNodesNotSelectedFilter);
        findPathButton.setOnAction(this::findPathButtonHandler);
        showConnectionButton.setId("btnShowConnection");
        showConnectionButton.addEventFilter(ActionEvent.ACTION, this::graphNodesNotSelectedFilter);
        showConnectionButton.setOnAction(this::showConnectionButtonHandler);
        newPlaceButton.setId("btnNewPlace");
        newPlaceButton.setOnAction(this::newPlaceButtonHandler);
        newConnectionButton.setId("btnNewConnection");
        newConnectionButton.addEventFilter(ActionEvent.ACTION, this::graphNodesNotSelectedFilter);
        newConnectionButton.setOnAction(this::newConnectionButtonHandler);
        changeConnectionButton.setId("btnChangeConnection");
        changeConnectionButton.addEventFilter(ActionEvent.ACTION, this::graphNodesNotSelectedFilter);
        changeConnectionButton.setOnAction(this::changeConnectionButtonHandler);

        HBox buttonBox = new HBox();
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setSpacing(15);
        buttonBox.setPadding(new Insets(15));
        buttonBox.addEventFilter(ActionEvent.ACTION, event -> {     // effectively disable buttons if there is no map
            if (imageView.getImage() == null)
                event.consume();
        });
        buttonBox.getChildren().addAll(findPathButton, showConnectionButton, newPlaceButton,
                newConnectionButton, changeConnectionButton);

        // each child of mapPane needs an id, so child.getId() does not return null (used in NameDialog: 55)
        imageView.setId("imageView");
        lineAndTextGroup.setId("lineAndTextGroup");
        lineAndTextGroup.setDisable(true);
        mapPane.getChildren().setAll(imageView, lineAndTextGroup);
        mapPane.setId("outputArea");

        VBox root = new VBox(menuBar, buttonBox, mapPane);

        scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("PathFinder");
        stage.setOnCloseRequest(this::unsavedChangesFilter);
        stage.show();
    }


////// helper methods for event handlers //////

    private void addGraphNode(String name, double x, double y) {
        GraphNode graphNode = new GraphNode(name, x, y);
        graphNode.setOnMouseClicked(this::placeSelectionHandler);
        listGraph.add(graphNode);
        mapPane.getChildren().add(graphNode);

        Text text = new Text(x + 8, y + 20, name);
        text.setFont(Font.font("arial", FontWeight.BOLD, 16));
        lineAndTextGroup.getChildren().add(text);
    }

    private void addEdge(GraphNode from, GraphNode to, String name, int time) {
        listGraph.connect(from, to, name, time);

        Line line = new Line(from.getCenterX(), from.getCenterY(), to.getCenterX(), to.getCenterY());
        line.setStrokeWidth(4);
        line.setStroke(Color.DIMGRAY);
        lineAndTextGroup.getChildren().add(0, line);        // place underneath Text objects
    }

    private void saveToFile() throws FileNotFoundException {
        try (PrintWriter writer = new PrintWriter(DEFAULT_IO_FILE_NAME)) {
            writer.println(imageView.getImage().getUrl());

            var graphNodes = listGraph.getNodes();
            if (graphNodes.size() == 0) {
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (GraphNode graphNode : graphNodes) {
                sb.append(graphNode).append(";").append(graphNode.getCenterX()).append(";")
                        .append(graphNode.getCenterY()).append(";");
            }
            sb.deleteCharAt(sb.length() - 1);       // remove last semicolon
            writer.println(sb);

            for (GraphNode graphNode : listGraph.getNodes()) {
                var edges = listGraph.getEdgesFrom(graphNode);
                for (var edge : edges) {
                    writer.println(String.format("%s;%s;%s;%d",
                            graphNode, edge.getDestination(), edge.getName(), edge.getWeight()));
                }
            }
        }
    }

    // expects at least one line
    private void loadFromFile() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(DEFAULT_IO_FILE_NAME))) {
            String url = reader.readLine();
            loadImage(url);

            String nodes = reader.readLine();
            if (nodes == null) {
                return;
            }

            String[] nodeData = nodes.split(";");
            for (int i = 0; i < nodeData.length; i += 3) {
                String name = nodeData[i];
                double x = Double.parseDouble(nodeData[i+1]);
                double y = Double.parseDouble(nodeData[i+2]);
                addGraphNode(name, x, y);
            }

            String edge;
            while ((edge = reader.readLine()) != null) {
                String[] edgeData = edge.split(";");
                GraphNode from = (GraphNode) mapPane.lookup("#" + edgeData[0]);
                GraphNode to = (GraphNode) mapPane.lookup("#" + edgeData[1]);
                if (listGraph.getEdgeBetween(from, to) == null) {
                    String name = edgeData[2];
                    int time = Integer.parseInt(edgeData[3]);
                    addEdge(from, to, name, time);
                }
            }
        }
    }

    private void loadImage(String url) {
        graphNodeSelection.clear();
        listGraph = new ListGraph<>();
        lineAndTextGroup.getChildren().clear();

        imageView.setImage(new Image(url));
        mapPane.getChildren().setAll(imageView, lineAndTextGroup);
        stage.sizeToScene();
        stage.centerOnScreen();
    }


////// event handlers and filters //////

    private void unsavedChangesFilter(Event event) {
        if (unsavedChanges.get()) {
            ConfirmDialog dialog = new ConfirmDialog("Unsaved changes, continue anyway?");
            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isEmpty() || result.get() == ButtonType.CANCEL) {
                event.consume();
            }
        }
    }

    private void graphNodesNotSelectedFilter(Event event) {
        if (!graphNodeSelection.isFull()) {
            ErrorDialog error = new ErrorDialog("Two places must be selected!");
            error.showAndWait();
            event.consume();
        }
    }

    private void newMapHandler(Event event) {
        loadImage(DEFAULT_MAP_URL);
        unsavedChanges.set(true);
    }

    private void openHandler(Event event) {
        unsavedChanges.set(false);
        try {
            loadFromFile();
        } catch (FileNotFoundException e) {
            ErrorDialog error = new ErrorDialog(String.format("File %s does not exist!", DEFAULT_IO_FILE_NAME));
            error.showAndWait();
        } catch (IOException e) {
            ErrorDialog error = new ErrorDialog("Could not read file. Unexpected file format.");
            error.showAndWait();
        }
    }

    private void saveHandler(Event event) {
        try {
            saveToFile();
        } catch (FileNotFoundException e) {
            return;
        }
        unsavedChanges.set(false);
    }

    private void saveImageHandler(Event event) {
        try {
            WritableImage image = scene.snapshot(null);
            BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);
            ImageIO.write(bufferedImage, "png", new File("capture.png"));
        } catch (IOException e) {
            ErrorDialog error = new ErrorDialog(e.getMessage());
            error.showAndWait();
        }
    }

    private void findPathButtonHandler(Event event) {
        GraphNode from = graphNodeSelection.getFromNode();
        GraphNode to = graphNodeSelection.getToNode();

        var path = listGraph.getPath(from, to);
        if (path == null) {
            InformationDialog dialog = new InformationDialog(String.format("There is no path between %s and %s.",
                    from.getId(), to.getId()));
            dialog.showAndWait();
        } else {
            PathDialog dialog = new PathDialog(path);
            dialog.setHeaderText(String.format("Path from %s to %s", from.getId(), to.getId()));
            dialog.showAndWait();
        }
    }

    private void showConnectionButtonHandler(Event event) {
        GraphNode from = graphNodeSelection.getFromNode();
        GraphNode to = graphNodeSelection.getToNode();

        var connection = listGraph.getEdgeBetween(from, to);
        if (connection == null) {
            ErrorDialog error = new ErrorDialog(String.format("There is no connection between %s and %s!",
                    from, to));
            error.showAndWait();
            return;
        }

        ConnectionDialog dialog = new ShowConnectionDialog(connection);
        dialog.setHeaderText(String.format("Connection from %s to %s", from.getId(), to.getId()));
        dialog.showAndWait();
    }

    private void newPlaceButtonHandler(Event event) {
        newPlaceButton.setDisable(true);
        imageView.setCursor(Cursor.CROSSHAIR);
        imageView.setOnMouseClicked(this::createNewPlaceHandler);
    }

    private void createNewPlaceHandler(MouseEvent event) {
        imageView.setCursor(Cursor.DEFAULT);
        imageView.setOnMouseClicked(null);
        newPlaceButton.setDisable(false);

        NameDialog nameDialog = new NameDialog(mapPane);
        Platform.runLater(nameDialog::requestNameFieldFocus);
        Optional<ButtonType> result = nameDialog.showAndWait();
        if (result.isEmpty() || result.get().equals(ButtonType.CANCEL)) {
            return;
        }

        String name = nameDialog.getName();
        double x = event.getX();
        double y = event.getY();
        addGraphNode(name, x, y);

        unsavedChanges.set(true);
    }

    private void placeSelectionHandler(MouseEvent event) {
        GraphNode graphNode = (GraphNode) event.getSource();
        if (graphNode.isSelected()) {
            graphNodeSelection.remove(graphNode);
        } else {
            graphNodeSelection.offer(graphNode);
        }
    }

    private void newConnectionButtonHandler(Event event) {
        GraphNode fromNode = graphNodeSelection.getFromNode();
        GraphNode toNode = graphNodeSelection.getToNode();

        if (listGraph.getEdgeBetween(fromNode, toNode) != null) {
            ErrorDialog error = new ErrorDialog(String.format("There is already a connection between %s and %s!",
                    fromNode, toNode));
            error.showAndWait();
            return;
        }

        ConnectionDialog dialog = new NewConnectionDialog();
        dialog.setHeaderText(String.format("Connection from %s to %s", fromNode, toNode));
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get().equals(ButtonType.CANCEL)) {
            return;
        }

        String name = dialog.getName();
        int time = dialog.getTime();
        addEdge(fromNode, toNode, name, time);

        unsavedChanges.set(true);
    }

    private void changeConnectionButtonHandler(Event event) {
        GraphNode fromNode = graphNodeSelection.getFromNode();
        GraphNode toNode = graphNodeSelection.getToNode();

        var connection = listGraph.getEdgeBetween(fromNode, toNode);
        if (connection == null) {
            ErrorDialog error = new ErrorDialog(String.format("There is no connection between %s and %s!",
                    fromNode, toNode));
            error.showAndWait();
            return;
        }

        ConnectionDialog dialog = new ChangeConnectionDialog(connection);
        dialog.setHeaderText(String.format("Connection from %s to %s", fromNode, toNode));
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get().equals(ButtonType.CANCEL)) {
            return;
        }

        int newTime = dialog.getTime();
        listGraph.setConnectionWeight(fromNode, toNode, newTime);

        unsavedChanges.set(true);
    }
}