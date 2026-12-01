package com.cmpt305.cmpt305groupwork;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.scene.image.*;

import java.util.List;

public class propertyDetailsPane extends VBox{

    private final Label addressLabel = new Label();
    private final Label neighborhoodLabel = new Label();
    private final Label assessedValue = new Label();
    private final Label coordinatesValue = new Label();
    Button savePropertyButton = new Button("Save");
    private PropertyAssessment prop;

    // Bookmarked/Favorites lists used in MainApplication.java
    private final List<PropertyAssessment> savedProperties;

    public propertyDetailsPane(Runnable onBack,
                               List<PropertyAssessment> savedProperties,
                               PropertyAssessments bookmarkedProperties){
        // Saved at initial runtime as aliases to the lists in MainApplication
        this.savedProperties = savedProperties;

        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_LEFT);
        setStyle("-fx-background-color: white;");

        // -- Back Button -- //
        Button backButton = new Button("Back to List");
        backButton.setStyle("-fx-background-color: black; -fx-text-fill:white;");
        backButton.setOnAction(e -> onBack.run());   // Perform the code passed from MainApplication

        // -- Save Button -- //
        savePropertyButton.setStyle("-fx-background-color: black;-fx-text-fill: white");
        savePropertyButton.setOnAction(event -> {
            if(prop == null) {return;}
            if (savedProperties.contains(prop)){
                savedProperties.remove(prop);
                bookmarkedProperties.getProperties().remove(prop);
            }
            else{
                savedProperties.add(prop);
                bookmarkedProperties.getProperties().add(prop);
            }
            updateSaveButton();
        });

        // -- Title -- //
        addressLabel.setFont(Font.font("System", FontWeight.BOLD, 26));

        // -- Image -- //
        ImageView house = pullImage();

        // -- Details (Grid pane to organize them in rows) -- //
        GridPane details = new GridPane();
        details.setHgap(20);
        details.setVgap(10);
        addRow(details, 0, "Neighborhood", neighborhoodLabel);
        addRow(details, 1, "Assessed Value", assessedValue);
        addRow(details, 2, "Coordinates", coordinatesValue);

        HBox top = new HBox(backButton);

        getChildren().addAll(top, house, addressLabel, new Separator(), details, savePropertyButton);
    }

    private ImageView pullImage(){
        // use google maps API to pull an image of the house (in process of getting Key)
        Image image = new Image("file:placeholder.png");
        ImageView home = new ImageView(image);
        home.setFitWidth(500);
        home.setPreserveRatio(true);

        return home;
    }

    private void updateSaveButton(){
        if (prop != null && savedProperties.contains(prop)){
            savePropertyButton.setText("Saved!");
            savePropertyButton.setStyle("-fx-background-color: black; -fx-text-fill: green");
        } else{
            savePropertyButton.setText("Save");
            savePropertyButton.setStyle("-fx-background-color: black; -fx-text-fill: white");
        }
    }

    public void showProperty(PropertyAssessment prop){
        this.prop = prop;
        addressLabel.setText(prop.getAddress());
        neighborhoodLabel.setText(prop.getNeighborhood());
        assessedValue.setText(Integer.toString(prop.getAssessedValue()));
        String coords = "Latitude: " + prop.getLatitude() + " | Longitude: " + prop.getLongitude();
        coordinatesValue.setText(coords);
        updateSaveButton();
    }

    private void addRow(GridPane grid, int row, String name, Label valueLabel){
        Label nameLabel = new Label(name + ":");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        valueLabel.setFont(Font.font(14));
        grid.add(nameLabel, 0, row);
        grid.add(valueLabel, 1, row);
    }

}
