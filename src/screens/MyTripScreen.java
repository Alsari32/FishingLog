package screens;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import model.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import storage.PhotoStore;

import java.io.File;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

public class MyTripScreen
{
    private final FishingLog fishingLog;
    private final PhotoStore photoStore;
    private Consumer<Trip> onEdit;
    private final ObservableList<Trip> trips = FXCollections.observableArrayList();

    public MyTripScreen(FishingLog fishingLog, PhotoStore photoStore)
    {
        this.fishingLog = fishingLog;
        this.photoStore = photoStore;
    }

    // Main decides what opens when Edit Trip is clicked
    public void setOnEdit(Consumer<Trip> onEdit)
    {
        this.onEdit = onEdit;
    }

    public void refresh()
    {
        trips.setAll(fishingLog.getAllTrips());
    }

    public VBox getView()
    {
        Label lblMyTrip = new Label("My Trips");
        lblMyTrip.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblMyTrip.setCache(false);

        // ---------------- TABLE ----------------------

        TableView<Trip> tblTrip = new TableView<>(trips);
        tblTrip.setPrefHeight(150);

        //-------------------- Date COLUMN --------------

        TableColumn<Trip, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDate().toString()));
        tblTrip.getColumns().add(colDate);
        colDate.setPrefWidth(200);

        //-------------------- Location COLUMN --------------

        TableColumn<Trip, String> colLocation = new TableColumn<>("Location");
        colLocation.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getLocation()));
        tblTrip.getColumns().add(colLocation);
        colLocation.setPrefWidth(300);

        //-------------------- FISH CAUGHT COLUMN --------------

        TableColumn<Trip, Integer> colFishCaught = new TableColumn<>("Fish caught");
        colFishCaught.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getFishCount()));
        tblTrip.getColumns().add(colFishCaught);
        colFishCaught.setPrefWidth(300);

        //---------------------- ADDS TRIP TO TABLE
        refresh();

        //----------------------- EDIT AND DELETE BUTTONS -----------------

        Button btnEdit = new Button("Edit Trip");
        Button btnDelete = new Button("Delete Trip");

        // Greyed out until a trip is selected
        btnEdit.disableProperty().bind(tblTrip.getSelectionModel().selectedItemProperty().isNull());
        btnDelete.disableProperty().bind(tblTrip.getSelectionModel().selectedItemProperty().isNull());

        btnEdit.setOnAction(event -> onEdit.accept(tblTrip.getSelectionModel().getSelectedItem()));
        btnDelete.setOnAction(event -> deleteTrip(tblTrip.getSelectionModel().getSelectedItem()));

        HBox tripButtons = new HBox(10, btnEdit, btnDelete);

        //----------------------- TRIP DETAILS -----------------

        Label lblDetailsTitle = new Label("Trip details");
        Label lblDetailsLocation = new Label("Location:");
        Label lblDetailsDate = new Label("Date:");

        lblDetailsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        lblDetailsTitle.setCache(false);

        lblDetailsLocation.setFont(Font.font("Arial", 15));
        lblDetailsLocation.setCache(false);

        lblDetailsDate.setFont(Font.font("Arial", 15));
        lblDetailsDate.setCache(false);





        // ---------------------------------- FISH DETAILS ----------------------------

        ObservableList<Fish> tripFish = FXCollections.observableArrayList();
        TableView<Fish> tblFish = new TableView<>(tripFish);
        tblFish.setPrefHeight(150);

        //-------------------- Species COLUMN --------------

        TableColumn<Fish, String> colSpecies = new TableColumn<>("Species");
        colSpecies.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getSpecies().toString()));
        tblFish.getColumns().add(colSpecies);
        colSpecies.setPrefWidth(100);

        // --------------------------- Weight COLUMN ---------------

        TableColumn<Fish,Double> colWeight = new TableColumn<>("Weight (lbs)");
        colWeight.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getWeightLbs()));
        tblFish.getColumns().add(colWeight);
        colWeight.setPrefWidth(100);

        // --------------------------- Size COLUMN ---------------

        TableColumn<Fish,Double> colSize = new TableColumn<>("Size (in)");
        colSize.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getSizeInches()));
        tblFish.getColumns().add(colSize);
        colSize.setPrefWidth(100);

        //-------------------- Bait COLUMN --------------

        TableColumn<Fish, String> colBait = new TableColumn<>("Bait");
        colBait.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBait()));
        tblFish.getColumns().add(colBait);
        colBait.setPrefWidth(100);

        // ---------------------------------- FISH PHOTO ----------------------------

        ImageView imgFish = new ImageView();
        imgFish.setFitWidth(200);
        imgFish.setFitHeight(150);
        imgFish.setPreserveRatio(true);

        Label lblPhotoStatus = new Label("No photo");

        StackPane photoBox = new StackPane(imgFish, lblPhotoStatus);
        photoBox.setPrefSize(200, 150);
        photoBox.setMinSize(200, 150);
        photoBox.setStyle("-fx-border-color: lightgray;");

        HBox fishAndPhoto = new HBox(10, tblFish, photoBox);

        //------------------- Listener --------------------

        tblTrip.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTrip, newTrip) -> {
                    if (newTrip == null) {
                        lblDetailsLocation.setText("Location:");
                        lblDetailsDate.setText("Date:");
                        tripFish.clear();
                    }
                    else {
                        String location = newTrip.getLocation();
                        lblDetailsLocation.setText("Location: " + location);
                        lblDetailsDate.setText("Date: " + newTrip.getDate());
                        tripFish.setAll(newTrip.getFish());

                        // Show the first photo right away
                        for (Fish f : newTrip.getFish())
                        {
                            if (f.hasPhoto())
                            {
                                tblFish.getSelectionModel().select(f);
                                break;
                            }
                        }
                    }
                });

        tblFish.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldFish, newFish) -> {

                    imgFish.setImage(null);
                    lblPhotoStatus.setText("No photo");

                    if (newFish == null || !newFish.hasPhoto())
                    {
                        return;
                    }

                    File file = photoStore.getFile(newFish.getPhotoName());

                    if (!file.exists())
                    {
                        lblPhotoStatus.setText("Photo file missing");
                        return;
                    }

                    Image image = new Image(file.toURI().toString(), 200, 150, true, true);

                    if (image.isError())
                    {
                        lblPhotoStatus.setText("Photo could not be opened");
                        return;
                    }

                    imgFish.setImage(image);
                    lblPhotoStatus.setText("");
                });

        // ----------------------- Detail box layout ---------------------

        VBox detailsBox = new VBox(5);
        detailsBox.setStyle("-fx-border-color: gray; -fx-padding: 10;");
        detailsBox.getChildren().addAll(
                lblDetailsTitle, lblDetailsLocation, lblDetailsDate,fishAndPhoto
        );



        //-----------------------   LAYOUT -----------------

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 15;");
        layout.setAlignment(Pos.TOP_LEFT);
        layout.getChildren().addAll(
                lblMyTrip, tblTrip, tripButtons, detailsBox
        );

        return layout;


    }

    private void deleteTrip(Trip trip)
    {
        Alert question = new Alert(Alert.AlertType.CONFIRMATION);
        question.setTitle("Delete trip");
        question.setHeaderText(null);
        question.setContentText("Delete the " + trip.getDate() + " trip to " + trip.getLocation()
                + "? Its fish and photos will be deleted too. This can't be undone.");

        if (question.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
        {
            return;
        }

        try
        {
            fishingLog.deleteTrip(trip);
        }
        catch (UncheckedIOException e)
        {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Delete trip");
            error.setHeaderText(null);
            error.setContentText("The trip could not be deleted. Please try again.");
            error.showAndWait();
            return;
        }

        for (Fish fish : trip.getFish())
        {
            if (fish.hasPhoto()) photoStore.delete(fish.getPhotoName());
        }

        refresh();
    }
}
