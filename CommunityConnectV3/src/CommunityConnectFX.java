
// Name: Marissa Herrera
// Date: December 7, 2026
// Project 3: CommunityConnect - Basic Service Request System

import java.util.ArrayList;
import java.util.HashMap;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class CommunityConnectFX extends Application {
    private final ArrayList<ServiceRequest> requests = new ArrayList<>();
    private final HashMap<Integer, String> dates = new HashMap<>();
    private final TextField nameField = new TextField();
    private final TextField locationField = new TextField();
    private final ComboBox<String> typeComboBox = new ComboBox<>();
    private final ComboBox<String> detailComboBox = new ComboBox<>();
    private final ToggleGroup severityGroup = new ToggleGroup();
    private final TextArea descriptionArea = new TextArea();
    private final TableView<ServiceRequest> requestTable = new TableView<>();
    private final Label totalLabel = new Label();
    private final Label highLabel = new Label();
    private final Label resolvedLabel = new Label();

    // Set up JavaFX controls and organize the form, table and statistics.
    @Override
    public void start(Stage primaryStage) {
        typeComboBox.getItems().addAll("Road", "Sanitation");
        typeComboBox.setPromptText("Select type");
        detailComboBox.setPromptText("Select detail");
        typeComboBox.setOnAction(e -> updateDetails());
        RadioButton low = new RadioButton("1 - Low");
        RadioButton medium = new RadioButton("2 - Moderate");
        RadioButton high = new RadioButton("3 - Serious");
        low.setToggleGroup(severityGroup);
        medium.setToggleGroup(severityGroup);
        high.setToggleGroup(severityGroup);
        low.setUserData(1);
        medium.setUserData(2);
        high.setUserData(3);
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);
        Button addButton = new Button("Add Request");
        Button clearButton = new Button("Clear");
        Button updateButton = new Button("Update Status");
        Button removeButton = new Button("Remove");

        GridPane form = new GridPane();
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(110);
        form.getColumnConstraints().add(labels);
        form.setHgap(10);
        form.setVgap(12);
        form.addRow(0, new Label("Name:"), nameField);
        form.addRow(1, new Label("Location:"), locationField);
        form.addRow(2, new Label("Request Type:"), typeComboBox);
        form.addRow(3, new Label("Detail:"), detailComboBox);
        form.addRow(4, new Label("Severity:"), new VBox(5, low, medium, high));
        form.addRow(5, new Label("Description:"), descriptionArea);
        form.add(new HBox(10, addButton, clearButton), 1, 6);
        VBox left = new VBox(12, new Label("Add New Request"), form);
        left.setPrefWidth(350);

        TableColumn<ServiceRequest, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getRequestId()));
        TableColumn<ServiceRequest, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(c -> new SimpleStringProperty(c.getValue() instanceof RoadRequest ? "Road" : "Sanitation"));
        TableColumn<ServiceRequest, String> detail = new TableColumn<>("Detail");
        detail.setCellValueFactory(c -> new SimpleStringProperty(getDetail(c.getValue())));
        TableColumn<ServiceRequest, String> priority = new TableColumn<>("Priority");
        priority.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriority()));
        TableColumn<ServiceRequest, String> status = new TableColumn<>("Status");
        status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        TableColumn<ServiceRequest, String> date = new TableColumn<>("Date Reported");
        date.setCellValueFactory(c -> new SimpleStringProperty(dates.get(c.getValue().getRequestId())));
        id.setPrefWidth(65);
        type.setPrefWidth(85);
        detail.setPrefWidth(125);
        priority.setPrefWidth(75);
        status.setPrefWidth(105);
        date.setPrefWidth(155);
        requestTable.getColumns().addAll(id, type, detail, priority, status, date);
        VBox right = new VBox(12, new Label("Service Requests"), requestTable,
                new HBox(10, updateButton, removeButton));
        VBox.setVgrow(requestTable, Priority.ALWAYS);
        HBox statistics = new HBox(35, totalLabel, highLabel, resolvedLabel);
        statistics.setPadding(new Insets(15, 0, 0, 0));
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        Label heading = new Label("CommunityConnect - Basic Service Request System");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        root.setTop(heading);
        BorderPane.setMargin(heading, new Insets(0, 0, 20, 0));
        root.setLeft(left);
        root.setCenter(right);
        BorderPane.setMargin(right, new Insets(0, 0, 0, 15));
        root.setBottom(statistics);

        // Connect each button to its event handler.
        addButton.setOnAction(e -> addRequest());
        clearButton.setOnAction(e -> clearForm());
        updateButton.setOnAction(e -> updateStatus());
        removeButton.setOnAction(e -> removeRequest());
        updateStatistics();
        primaryStage.setTitle("CommunityConnect - Basic Service Request System");
        primaryStage.setScene(new Scene(root, 1040, 520));
        primaryStage.show();
    }

    private String getDetail(ServiceRequest request) {
        if (request instanceof RoadRequest) {
            return ((RoadRequest) request).getRoadCondition();
        }
        return ((SanitationRequest) request).getSanitationType();
    }

    // Change the available details whenever the request type changes.
    private void updateDetails() {
        detailComboBox.setValue(null);
        detailComboBox.getItems().clear();
        if ("Road".equals(typeComboBox.getValue())) {
            detailComboBox.getItems().addAll("POTHOLE", "SIDEWALK", "ROAD DAMAGE");
        } else if ("Sanitation".equals(typeComboBox.getValue())) {
            detailComboBox.getItems().addAll("TRASH", "ILLEGAL DUMPING", "WASTE");
        }
    }

    // Validate all required inputs before creating a request.
    private boolean validateForm() {
        String message = null;
        if (nameField.getText().trim().isEmpty()) message = "Please enter a name.";
        else if (locationField.getText().trim().isEmpty()) message = "Please enter a location.";
        else if (typeComboBox.getValue() == null) message = "Please select a request type.";
        else if (detailComboBox.getValue() == null) message = "Please select a detail.";
        else if (severityGroup.getSelectedToggle() == null) message = "Please select a severity.";
        else if (descriptionArea.getText().trim().isEmpty()) message = "Please enter a description.";
        if (message != null) {
            showAlert(Alert.AlertType.ERROR, "Missing Information", message);
            return false;
        }
        return true;
    }

    // Reuse the Project 2 constructors for automatic IDs and priority.
    private void addRequest() {
        if (!validateForm()) return;
        String name = nameField.getText();
        String location = locationField.getText();
        String description = descriptionArea.getText();
        String detail = detailComboBox.getValue();
        int severity = (Integer) severityGroup.getSelectedToggle().getUserData();
        try {
            ServiceRequest request;
            if ("Road".equals(typeComboBox.getValue())) {
                request = new RoadRequest(name, location, description, 0, severity, detail);
            } else {
                request = new SanitationRequest(name, location, description, 0, severity, detail);
            }
            dates.put(request.getRequestId(), LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("M/d/yyyy h:mm a")));
            requests.add(request);
            requestTable.getItems().add(request);
            updateStatistics();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Request Added",
                    "Request #" + request.getRequestId() + " added successfully.\nPriority: "
                    + request.getPriority() + "\nStatus: " + request.getStatus());
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Information", e.getMessage());
        }
    }

    private void clearForm() {
        nameField.clear();
        locationField.clear();
        typeComboBox.setValue(null);
        updateDetails();
        severityGroup.selectToggle(null);
        descriptionArea.clear();
    }

    // Advance the selected request through the required status sequence.
    private void updateStatus() {
        ServiceRequest request = requestTable.getSelectionModel().getSelectedItem();
        if (request == null) {
            showAlert(Alert.AlertType.ERROR, "No Selection", "Please select a request.");
            return;
        }
        if (request.getStatus().equals("REPORTED")) request.setStatus("IN PROGRESS");
        else if (request.getStatus().equals("IN PROGRESS")) request.setStatus("RESOLVED");
        requestTable.refresh();
        updateStatistics();
        showAlert(Alert.AlertType.INFORMATION, "Status Updated", "Request #"
                + request.getRequestId() + " status: " + request.getStatus());
    }

    // Confirm deletion and remove by unique ID, not by duplicate equality.
    private void removeRequest() {
        int index = requestTable.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showAlert(Alert.AlertType.ERROR, "No Selection", "Please select a request.");
            return;
        }
        ServiceRequest request = requestTable.getItems().get(index);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to remove this request? This action cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            requests.removeIf(r -> r.getRequestId() == request.getRequestId());
            requestTable.getItems().remove(index);
            dates.remove(request.getRequestId());
            updateStatistics();
        }
    }

    // Recount the requests after every addition, update or removal.
    private void updateStatistics() {
        int high = 0;
        int resolved = 0;
        for (ServiceRequest request : requests) {
            if ("HIGH".equals(request.getPriority())) high++;
            if ("RESOLVED".equals(request.getStatus())) resolved++;
        }
        totalLabel.setText("Total Requests: " + requests.size());
        highLabel.setText("High Priority: " + high);
        resolvedLabel.setText("Resolved: " + resolved);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

