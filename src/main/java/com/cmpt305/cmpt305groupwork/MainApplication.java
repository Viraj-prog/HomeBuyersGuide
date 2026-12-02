package com.cmpt305.cmpt305groupwork;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainApplication extends Application {
    private TilePane cardView;
    private PropertyAssessments properties;
    private PropertyAssessments filteredProperties;
    private ScrollPane scroller;

    private final List<PropertyAssessment> savedProperties = new ArrayList<>();
    private final PropertyAssessments bookmarkedProperties = new PropertyAssessments();

    // map
    private MapPane mapPane;

    // details
    private propertyDetailsPane detailsPane;
    private BorderPane borderPane;
    private ScrollPane detailScroller;

    // filtered states
    private String neighborhoodFilter = null;
    private String addressFilter = null;
    private int budgetMinFilter = -1;
    private int budgetMaxFilter = 2000000000;

    // Moved some boxes to be global to work with reset button
    private ComboBox<String> searchAddressBar;
    private ComboBox<String> searchNeighborhoodBar;
    private TextField minBudgetField;
    private TextField maxBudgetField;
    private Label budgetMessage;

    @Override
    public void start(Stage stage) throws IOException {

        // -- PropertyAssessments -- //
        if (!loadProperties()){
            return;
        }

        // -- Scroller & Property Cards -- //
        cardView = createNewCardView(filteredProperties);
        scroller = new ScrollPane();
        scroller.setContent(cardView);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); //removes horizontal scrolling
        scroller.setFitToWidth(true);

        // -- Labels -- //
        Label neighborhoodLabel = new Label("Filter by Neighborhood");
        Label propertyValueLabel = new Label("Property Value");

        //TODO: fix map

        // -- Map (pins follow the properties shown in the cards) -- //
        mapPane = new MapPane();
        mapPane.setProperties(properties.getProperties());

        // -- Details page -- //
        detailsPane = new propertyDetailsPane(
                () -> { // Runnable, basically passes the following as a piece of code to the propertyDetailsPane class
                    filterProperties(properties);   // refreshes buttons, maybe update for a specific propertyCard?
                    borderPane.setCenter(scroller); // updates borderPane to the scroller instead of the detailsPane.
                },
                savedProperties,
                bookmarkedProperties
        );
        detailScroller = new ScrollPane(detailsPane);
        detailScroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); //removes horizontal scrolling
        detailScroller.setFitToWidth(true);

        // -- Separators -- //
        Separator sep0 = new Separator();
        Separator sep1 = new Separator();
        sep1.setPadding(new Insets(10));
        Separator sep2 = new Separator();
        sep2.setPadding(new Insets(10));

        // -- Min / Max Budget Boxes -- //
        VBox budgetFilterBox = createBudgetFilterBox(filteredProperties);

        // -- Reset Filters Buttons -- //
        Button resetFilters = createResetButton("Reset all Filters", this::resetAll);
        Button resetNeighborhoodButton = createResetButton("Clear Neighborhood", this::resetNeighborhood);
        Button resetAddressButton = createResetButton("Clear Address", this::resetAddress);

        // -- ComboBoxes -- //
        searchAddressBar = createSearchAddressBar(filteredProperties);
        searchNeighborhoodBar = createSearchNeighborhoodBar(filteredProperties);
        searchAddressBar.setPromptText("search for an address");

        // -- BorderPane Structure -- //
        //Top Section
        ToggleButton listViewButton = new ToggleButton("List View");
        ToggleButton mapViewButton = new ToggleButton("Map View");
        ToggleGroup viewToggle = new ToggleGroup();
        listViewButton.setToggleGroup(viewToggle);
        mapViewButton.setToggleGroup(viewToggle);
        listViewButton.setSelected(true);

        // keep one button always selected
        viewToggle.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);
            }
        });

        HBox topSection = new HBox(10);
        topSection.setPadding(new Insets(10));
        topSection.getChildren().addAll(listViewButton, mapViewButton, searchAddressBar, resetAddressButton);
        topSection.setAlignment(Pos.TOP_CENTER);

        //Left Section
        VBox leftSection = new VBox();
        leftSection.getChildren().addAll(sep0,neighborhoodLabel,searchNeighborhoodBar, resetNeighborhoodButton,
                sep1,propertyValueLabel,budgetFilterBox,
                sep2, resetFilters
                );
        leftSection.setPadding(new Insets(5));
        leftSection.setSpacing(10);

        //BorderPane
        borderPane = new BorderPane();
        borderPane.setCenter(scroller);
        borderPane.setTop(topSection);
        borderPane.setLeft(leftSection);

        listViewButton.setOnAction(event -> {
            borderPane.setLeft(leftSection);
            borderPane.setCenter(scroller);
        });
        mapViewButton.setOnAction(event -> {
            borderPane.setLeft(leftSection);
            borderPane.setCenter(mapPane);
        });

        Scene scene = new Scene(borderPane, 1200, 600);

        //view saved
        Button viewSaved = new Button("Saved Properties");

        viewSaved.setFocusTraversable(false); //get rid of blue highlight of button.
        topSection.getChildren().add(viewSaved);

        viewSaved.setOnAction(event -> {
            //savedPropertiesPage(borderPane);
            stage.setScene(savedPropertiesPageV2(stage,scene));

        });

        // -- Window/Stage -- //
        stage.setResizable(true);
        stage.setMinHeight(600);
        stage.setMinWidth(1200);
        stage.setTitle("CMPT 305");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (mapPane != null) {
            mapPane.dispose();
        }
        System.exit(0);
    }

    //From: Philip Mees -- Determines actions for filtering by searched Addresses
    private ComboBox<String> createSearchAddressBar(PropertyAssessments properties){
        ObservableList<String> addresses = FXCollections.observableList((new ArrayList<>(properties.findUniqueAddresses())));
        FilteredList<String> filteredAddresses = new FilteredList<>(addresses, s -> true);

        ComboBox<String> comboBox = new ComboBox<>(filteredAddresses);
        comboBox.setEditable(true);

        // Flag to avoid recursive updates
        final boolean[] ignore = {false};

        // ---- 1. Filter when the user types ----
        comboBox.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (ignore[0]) {
                return;
            }

            // Defer filtering until after JavaFX finishes updating caret/selection
            Platform.runLater(() -> {
                String filter = (newText == null) ? "" : newText.trim().toLowerCase();

                if (filter.isEmpty()) {
                    filteredAddresses.setPredicate(s -> true);
                } else {
                    filteredAddresses.setPredicate(address -> address.toLowerCase().contains(filter));
                }

                // Only reopen popup when user is typing text (not when selecting)
                if (!comboBox.isShowing() && !filter.isEmpty()) {
                    try {
                        comboBox.show();
                    } catch (Exception ignored) {
                        // Ignore internal selection exceptions safely
                    }
                }
            });
        });

        // ---- 2. When an address is selected, safely update the editor ----
        comboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                addressFilter = null;
                return;
            }

            ignore[0] = true;
            Platform.runLater(() -> {
                System.out.println(newVal + "in cSABar");
                System.out.println(newVal);
                comboBox.getEditor().setText(newVal);
                addressFilter = newVal;
                filterProperties(properties);
                ignore[0] = false;
            });
        });

        return comboBox;
    }

    //From: Philip Mees
    private ComboBox<String> createSearchNeighborhoodBar(PropertyAssessments properties){
        ObservableList<String> neighborhoodNames = FXCollections.observableList((new ArrayList<>(properties.findUniqueNeighborhoods())));
        FilteredList<String> filteredNeighborhoods = new FilteredList<>(neighborhoodNames, s -> true);

        ComboBox<String> comboBox = new ComboBox<>(filteredNeighborhoods);
        comboBox.setEditable(true);

        // Flag to avoid recursive updates
        final boolean[] ignore = {false};

        // ---- 1. Filter when the user types ----
        comboBox.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (ignore[0]) {
                return;
            }

            // Defer filtering until after JavaFX finishes updating caret/selection
            Platform.runLater(() -> {
                String filter = (newText == null) ? "" : newText.trim().toLowerCase();

                if (filter.isEmpty()) {
                    filteredNeighborhoods.setPredicate(s -> true);
                } else {
                    filteredNeighborhoods.setPredicate(neighborhood -> neighborhood.toLowerCase().contains(filter));
                }

                // Only reopen popup when user is typing text (not when selecting)
                if (!comboBox.isShowing() && !filter.isEmpty()) {
                    try {
                        comboBox.show();
                    } catch (Exception ignored) {
                        // Ignore internal selection exceptions safely
                    }
                }
            });
        });

        // ---- 2. When a neighborhood is selected, safely update the editor ----
        comboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                neighborhoodFilter = null;
                return;
            }

            ignore[0] = true;
            Platform.runLater(() -> {
                System.out.println("Updated value " + newVal);
                neighborhoodFilter = newVal;
                filterProperties(properties);
                ignore[0] = false;
            });
        });

        return comboBox;
    }

    // Budget Boxes
    private VBox createBudgetFilterBox(PropertyAssessments properties){
        minBudgetField = createNumberField("Min Budget: ");
        maxBudgetField = createNumberField("Max Budget: ");

        Button applyButton = new Button ("Apply");
        Button resetBudgetButton = createResetButton("Clear Budget", this::resetBudget);

        // Show message if user enters something invalid
        budgetMessage = new Label();
        budgetMessage.setTextFill(Color.RED);

        // Event Handling (parse text in boxes)
        EventHandler<ActionEvent> applyBudget = event -> {
            int min = budgetMinFilter;
            int max = budgetMaxFilter;

            if(!minBudgetField.getText().isBlank()){
                min = Integer.parseInt(minBudgetField.getText().trim());
            }
            if(!maxBudgetField.getText().isBlank()){
                max = Integer.parseInt(maxBudgetField.getText().trim());
            }

            // Catch an invalid price range
            if (max >= 0 && min > max){
                budgetMessage.setText("Min cannot be more than Max");
                return;
            }

            budgetMessage.setText("");
            budgetMinFilter = min;
            budgetMaxFilter = max;
            System.out.println("Budget Range: " + min + " - " + max);
            filterProperties(properties);
        };

        applyButton.setOnAction(applyBudget);
        minBudgetField.setOnAction(applyBudget);
        maxBudgetField.setOnAction(applyBudget);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttons = new HBox(applyButton, spacer, resetBudgetButton);

        return new VBox(10, new Label("Minimum"), minBudgetField, new Label("Maximum"), maxBudgetField, buttons, budgetMessage);
    }

    // Make the textfield digits only
    private TextField createNumberField(String text){
        TextField field = new TextField();
        field.setPromptText(text);
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,9}") ? change : null));
        return field;
    }

    // Not sure what does yet
    private TilePane createPropertyCardsv2(List<VBox> propertyCards){
        TilePane tmpTilePane = new TilePane();
        for (VBox card : propertyCards){
            tmpTilePane.getChildren().add(card);
        }
        return tmpTilePane;
    }

    // Not sure what does yet
    private void createPropertyCards(List<VBox> propertyCards, TilePane cardView){
        for (VBox card : propertyCards){
            cardView.getChildren().add(card);
        }
    }

    // Creates the list of propertyCards objects. Each card corresponds to a property.
    private List<VBox> createPropertyCardsList(PropertyAssessments properties){
        List<VBox> propertyCardsList = new ArrayList<>();
        String idName;
        for (int i=0;i<properties.getSize();i++){
            PropertyAssessment prop = properties.getProperty(i);
            if (!prop.getAddress().strip().equalsIgnoreCase("-1")) {
                idName = "propertyCard" + i;
                propertyCardsList.add(createIndividualPropertyCard(prop, idName));
            }
        }
        return propertyCardsList;
    }

    // Creates a propertyCard that goes inside the list, holds information based on the property given.
    private VBox createIndividualPropertyCard(PropertyAssessment property, String idName){
        VBox card = new VBox(3);
        HBox hBox0 = new HBox();

        String addressStr = property.getHouseNumber()+" "+property.getStreetName();
        Text assessedValueText = new Text(String.valueOf(property.getAssessedValue()));
        Text neighborhoodText = new Text(property.getNeighborhood());
        Label addressLabel = new Label(addressStr);
        Button viewPropertyButton = new Button("View");
        Button savePropertyButton = new Button("Save");

        card.getChildren().addAll(addressLabel,neighborhoodText, hBox0);
        hBox0.setSpacing(5);
        hBox0.getChildren().addAll(assessedValueText,viewPropertyButton,savePropertyButton);
        HBox.setMargin(assessedValueText,new Insets(5,15,0,0));
        VBox.setMargin(hBox0,new Insets(5,0,0,0));
        card.setPadding(new Insets(10));

        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(1.0);
        dropShadow.setOffsetX(3.0);
        dropShadow.setOffsetY(3.0);
        dropShadow.setColor(Color.color(0, 0, 0,0.05));


        // -- View Button -- //
        viewPropertyButton.setStyle("-fx-background-color: black;-fx-text-fill: white");
        viewPropertyButton.setEffect(dropShadow);
        viewPropertyButton.setId(idName);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        card.setEffect(dropShadow);
        viewPropertyButton.setOnAction(event -> {
                //System.out.println("I was pressed: "+viewPropertyButton.getId());
                //System.out.println(property);
                detailsPane.showProperty(property);
                detailScroller.setVvalue(0);
                borderPane.setCenter(detailScroller);
        });

        // -- Save Button -- //
        savePropertyButton.setStyle("-fx-background-color: black;-fx-text-fill: white");
        savePropertyButton.setEffect(dropShadow);
        savePropertyButton.setOnAction(event -> modifyFavorites(savePropertyButton, property));

        // -- Check if save button should already be saved -- //
        if (savedProperties.contains(property)){
            savePropertyButton.setText("Saved!");
            savePropertyButton.setStyle("-fx-background-color: black; -fx-text-fill: green");
        }

        return card;
    }

    // Creates the visual(?) cards for the
    private TilePane createNewCardView(PropertyAssessments properties){
        TilePane tmp = createPropertyCardsv2(createPropertyCardsList(properties));
        tmp.setHgap(20);
        tmp.setVgap(20);
        return tmp;
    }

    // Method updates the card view based on a specific argument(s)
    private void filterProperties(PropertyAssessments properties){

        filteredProperties = properties;
        cardView.getChildren().clear(); // remove all children from the cardView

        if (neighborhoodFilter != null){
            filteredProperties = new PropertyAssessments(filteredProperties.filterByNeighborhood(neighborhoodFilter));
            System.out.println("Neighborhood: " + neighborhoodFilter);
        }
        if (addressFilter != null){
            filteredProperties = new PropertyAssessments(filteredProperties.filterByAddress(addressFilter));
            System.out.println("Address: " + addressFilter);
        }
        if (budgetMinFilter >= 0 || budgetMaxFilter >= 0){
            filteredProperties = new PropertyAssessments(filteredProperties.filterByBudget(budgetMinFilter, budgetMaxFilter));
            System.out.println("Budget: " + budgetMinFilter + " - " + budgetMaxFilter);
        }

        createPropertyCards(createPropertyCardsList(filteredProperties), cardView);

        // This part filters the points on the map based on the neighbourhood.
        if (mapPane != null){
            mapPane.setProperties(filteredProperties.getProperties());
        }

    }

    // Reset handling
    private Button createResetButton(String text, Runnable action){
        Button button = new Button(text);
        button.setOnAction(event -> {
            action.run();
            filterProperties(properties);
        });
        return button;
    }
    private void resetAll(){
        resetNeighborhood();
        resetAddress();
        resetBudget();
    }
    private void resetNeighborhood(){
        neighborhoodFilter = null;
        searchNeighborhoodBar.setValue(null);
    }
    private void resetAddress(){
        addressFilter = null;
        searchAddressBar.setValue(null);
    }
    private void resetBudget(){
        budgetMinFilter = -1;
        budgetMaxFilter = 2000000000;
        minBudgetField.clear();
        maxBudgetField.clear();
    }

    // Adding/Removing to saved properties
    private void modifyFavorites(Button button, PropertyAssessment prop){
        if (!savedProperties.contains(prop)){
            savedProperties.add(prop);
            bookmarkedProperties.getProperties().add(prop);
            button.setText("Saved!");
            button.setStyle("-fx-background-color: black; -fx-text-fill: green");
        } else{
            savedProperties.remove(prop);
            bookmarkedProperties.getProperties().remove(prop);
            button.setText("Save");
            button.setStyle("-fx-background-color: black; -fx-text-fill: white");
        }
    }

    // Load properties
    private boolean loadProperties(){
        // -- PropertyAssessments -- //
        String csvFileName = "Property_Assessment_Data_2026_Small.csv";
        //csvFileName = "Property_Assessment_Data_2026.csv";
        try{

            properties = new PropertyAssessments(csvFileName);
            System.out.println(properties.getSize());

            properties = new PropertyAssessments(properties.filterByAssessmentClass("Residential"));
            filteredProperties = properties;

            System.out.println(filteredProperties.getSize());
        }
        catch(IOException e){
            System.out.println("Error in opening " + csvFileName);
            return false; // do not proceed with no file
        }

        return true;
    }

    private Scene savedPropertiesPageV2(Stage stage, Scene scene){
        HBox root = new HBox();
        VBox leftSide = new VBox();
        Button backButton = new Button("Back");
        Label propertiesTitle = new Label("Properties");
        TilePane propertyList = createNewCardView(bookmarkedProperties);
        ScrollPane scrollPane = new ScrollPane(propertyList);
        VBox.setVgrow(scrollPane, Priority.ALWAYS); // makes VBox big

        VBox rightSide = new VBox();
        Label propertyValueTitle = new Label("Property Values");
        BarChart<String, Number> barChart = createBarChart();
        rightSide.getChildren().addAll(propertyValueTitle,barChart);

        leftSide.getChildren().addAll(backButton, propertiesTitle, scrollPane);
        leftSide.setMaxWidth(300);
        leftSide.setMinHeight(500);
        propertyList.setMaxWidth(300);
        propertyList.setMinHeight(500);

        root.getChildren().addAll(leftSide,rightSide);
        backButton.setOnAction(event -> stage.setScene(scene));

        return new Scene(root);
    }

    private BarChart<String,Number> createBarChart(){
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Address");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Value ($)");
        yAxis.setLowerBound(-1000);
        yAxis.setUpperBound(1000);
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setAnimated(true);
        barChart.setLegendVisible(true);  // default

        barChart.setMinWidth(200);
        barChart.setMaxWidth(600);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        for (PropertyAssessment property : savedProperties) {
            String addressStr = property.getHouseNumber()+" "+property.getStreetName();
            series.getData().add(new XYChart.Data<>(addressStr, property.getAssessedValue()));
        }

        barChart.getData().add(series);
        return barChart;
    }

}
