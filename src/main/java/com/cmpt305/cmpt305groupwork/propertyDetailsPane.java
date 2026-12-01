package com.cmpt305.cmpt305groupwork;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

public class propertyDetailsPane extends VBox{

    private final Label addressLabel = new Label();
    private final Label neighborhoodLabel = new Label();
    private final Label assessedValue = new Label();
    private final Label coordinatesValue = new Label();

    public propertyDetailsPane(Runnable onBack){
        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_LEFT);
        setStyle("-fx-background-color: white;");

        // -- Back Button -- //
        Button backButton = new Button("Back to List");
        backButton.setStyle("-fx-background-color: black; -fx-text-fill:white;");
        backButton.setOnAction(e -> onBack.run());

        // -- Title -- //
        addressLabel.setFont(Font.font("System", FontWeight.BOLD, 26));

        // -- Details (Grid pane to organize them in rows) -- //
        GridPane details = new GridPane();
        details.setHgap(20);
        details.setVgap(10);
        addRow(details, 0, "Neighborhood", neighborhoodLabel);
        addRow(details, 1, "Assessed Value", assessedValue);
        addRow(details, 2, "Coordinates", coordinatesValue);

        HBox top = new HBox(backButton);

        getChildren().addAll(top, addressLabel, new Separator(), details);
    }

    public void showProperty(PropertyAssessment prop){
        addressLabel.setText(prop.getAddress());
        neighborhoodLabel.setText(prop.getNeighborhood());
        assessedValue.setText(Integer.toString(prop.getAssessedValue()));
        String coords = "Latitude: " + prop.getLatitude() + " | Longitude: " + prop.getLongitude();
        coordinatesValue.setText(coords);
    }

    private void addRow(GridPane grid, int row, String name, Label valueLabel){
        Label nameLabel = new Label(name + ":");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        valueLabel.setFont(Font.font(14));
        grid.add(nameLabel, 0, row);
        grid.add(valueLabel, 1, row);
    }

}
