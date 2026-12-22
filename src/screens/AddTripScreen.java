package screens;
import javafx.stage.FileChooser;
import model.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import storage.PhotoStore;

import java.io.File;
import java.io.UncheckedIOException;
import java.time.LocalDate;


public class AddTripScreen
{
    private final FishingLog fishingLog;
    private final PhotoStore photoStore;
    private final Trip editingTrip;      // null when adding a new trip
    private final Runnable onEditDone;
    private final Label lblError = new Label();
    private Spot pickedSpot;
    private File chosenPhoto;

    // For adding a new trip
    public AddTripScreen(FishingLog fishingLog, PhotoStore photoStore)
    {
        this(fishingLog, photoStore, null, null);
    }

    // For editing a saved trip. onEditDone runs after Save Changes or Cancel.
    public AddTripScreen(FishingLog fishingLog, PhotoStore photoStore, Trip editingTrip, Runnable onEditDone)
    {
        this.fishingLog = fishingLog;
        this.photoStore = photoStore;
        this.editingTrip = editingTrip;
        this.onEditDone = onEditDone;
    }

    public VBox getView()
    {
        Label lblTitle = new Label("Add Trip");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // ---------------- TRIP INPUTS ----------------------

        Label lblLocation = new Label("Location");
        TextField txtLocation = new TextField();
        txtLocation.setPrefWidth(250);

        Label lblDate = new Label("Date");
        DatePicker datePicker = new DatePicker();
        datePicker.setPrefWidth(150);




        HBox tripRow = new HBox(10, lblLocation, txtLocation, lblDate, datePicker);
        tripRow.setAlignment(Pos.CENTER_LEFT);

        // ------------------- SPOT ROW ------------------

        Button btnPickSpot = new Button("Pick on map");
        btnPickSpot.setStyle("-fx-background-color: #2f6fed; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 24;");

        Label lblSpot = new Label("No Spot picked");
        HBox spotRow = new HBox(10, btnPickSpot, lblSpot);
        spotRow.setAlignment(Pos.CENTER_LEFT);

        // ---------------- FISH INPUTS ----------------------

        Label lblFishTitle = new Label("Fish caught on this trip");
        lblFishTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label lblSpecies = new Label("Species");
        ComboBox<Species> cbSpecies = new ComboBox<>();
        cbSpecies.getItems().addAll(Species.values());
        cbSpecies.setPrefWidth(175);

        Label lblWeight = new Label("Weight (lbs)");
        TextField txtWeight = new TextField();
        txtWeight.setPrefWidth(55);

        Label lblSize = new Label("Size (in)");
        TextField txtSize = new TextField();
        txtSize.setPrefWidth(55);

        Label lblBait = new Label("Bait");
        TextField txtBait = new TextField();
        txtBait.setPrefWidth(100);

        HBox fishRow = new HBox(6, lblSpecies, cbSpecies, lblWeight, txtWeight,
                lblSize, txtSize, lblBait, txtBait);
        fishRow.setAlignment(Pos.CENTER_LEFT);

        //----------- Buttons --------------------

        Button btnAddFish = new Button("Add Fish");
        Button btnRemoveFish = new Button("Remove Fish");

        Button btnChoosePhoto = new Button("Choose photo");
        Label lblPhoto = new Label("No photo chosen");

        HBox fishButtons = new HBox(10, btnAddFish, btnRemoveFish, btnChoosePhoto, lblPhoto);
        fishButtons.setAlignment(Pos.CENTER_LEFT);

        Button btnSaveTrip = new Button("Save Trip");
        btnSaveTrip.setStyle("-fx-background-color: #2f6fed; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 24;");

        HBox saveRow = new HBox(10, btnSaveTrip);

        // ---------------- TABLE ----------------------

        ObservableList<Fish> pendingFish = FXCollections.observableArrayList();
        TableView<Fish> tblFish = new TableView<>(pendingFish);
        tblFish.setPrefHeight(150);

        //-------------------- Species COLUMN --------------

        TableColumn<Fish, String> colSpecies = new TableColumn<>("Species");
        colSpecies.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getSpecies().toString()));
        tblFish.getColumns().add(colSpecies);
        colSpecies.setPrefWidth(220);

        // --------------------------- Weight COLUMN ---------------

        TableColumn<Fish,Double> colWeight = new TableColumn<>("Weight (lbs)");
        colWeight.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getWeightLbs()));
        tblFish.getColumns().add(colWeight);
        colWeight.setPrefWidth(130);

        // --------------------------- Size COLUMN ---------------

        TableColumn<Fish,Double> colSize = new TableColumn<>("Size (in)");
        colSize.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getSizeInches()));
        tblFish.getColumns().add(colSize);
        colSize.setPrefWidth(110);

        //-------------------- Bait COLUMN --------------

        TableColumn<Fish, String> colBait = new TableColumn<>("Bait");
        colBait.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBait()));
        tblFish.getColumns().add(colBait);
        colBait.setPrefWidth(185);

        // ---------------- ERROR BOX ----------------------

        lblError.setStyle("-fx-background-color: #fde8e8; -fx-border-color: #c62828; "
                + "-fx-text-fill: #c62828; -fx-border-radius: 4; "
                + "-fx-background-radius: 4; -fx-padding: 8;");
        lblError.setMaxWidth(Double.MAX_VALUE);
        lblError.setWrapText(true);
        hideError();

        // --------------------- ADD FISH BUTTON -------------------

        btnAddFish.setOnAction(event ->{

            hideError();

            try {

                Species species = cbSpecies.getValue();
                double weight = Double.parseDouble(txtWeight.getText().trim());
                double size = Double.parseDouble(txtSize.getText().trim());
                String bait = txtBait.getText();

                Fish fish = new Fish(species,weight,size,bait,null);

                if (chosenPhoto != null)
                {
                    String photoName = photoStore.copyIn(chosenPhoto);
                    fish = new Fish(species,weight,size,bait,photoName);
                }

                pendingFish.add(fish);

                chosenPhoto = null;
                lblPhoto.setText("No photo chosen");

            } catch (NumberFormatException e)
            {
                showError("Weight and size must be numbers");
            }
            catch (IllegalArgumentException e)
            {
                showError(e.getMessage());
            }

            catch (UncheckedIOException e)
            {
                showError("The photo could not be copied. Please try again.");
            }
        });

        // --------------------- Remove FISH BUTTON -------------------

        btnRemoveFish.setOnAction(event ->{

            hideError();

            Fish selectedFish = tblFish.getSelectionModel().getSelectedItem();

            if(selectedFish!= null)
            {
                pendingFish.remove(selectedFish);
            }
            else
            {
                showError("Select a fish to remove");
            }
        });

        // --------------------------- Pick a spot button ------------------

        btnPickSpot.setOnAction(actionEvent -> {

            Spot spot = new MapPicker().pickSpot();

            if (spot != null) {
                pickedSpot = spot;
                lblSpot.setText("Spot picked");
            }
        });

        // ------------------------ PICK A PHOTO BUTTON ----------------

        btnChoosePhoto.setOnAction(actionEvent -> {

            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose a fish photo");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Pictures", "*.jpg", "*.jpeg", "*.png"));

            File file = chooser.showOpenDialog(btnChoosePhoto.getScene().getWindow());

            if (file != null)
            {
                chosenPhoto = file;
                lblPhoto.setText(file.getName());
            }
        });

        // --------------------- SAVE TRIP BUTTON -------------------

        btnSaveTrip.setOnAction(actionEvent -> {

            hideError();

            try {
                String location = txtLocation.getText();
                LocalDate date = datePicker.getValue();

                Trip trip = new Trip(location, date,pickedSpot);

                for (Fish f : pendingFish) {
                    trip.addFish(f);
                }

                // A photo is only saved once Add Fish is clicked
                if (chosenPhoto != null)
                {
                    Alert warning = new Alert(Alert.AlertType.CONFIRMATION);
                    warning.setTitle("Photo not added");
                    warning.setHeaderText(null);
                    warning.setContentText("The photo you chose isn't attached to a fish. "
                            + "To keep it, press Cancel, enter the fish and click Add Fish. "
                            + "Press OK to save the trip without the photo.");

                    if (warning.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
                    {
                        return;
                    }
                }

                if (editingTrip != null)
                {
                    fishingLog.updateTrip(trip.withId(editingTrip.getId()));
                    deleteRemovedPhotos(trip);
                    onEditDone.run();
                    return;
                }

                fishingLog.addTrip(trip);

                //Clear form
                txtLocation.clear();
                datePicker.setValue(null);
                cbSpecies.setValue(null);
                txtWeight.clear();
                txtSize.clear();
                txtBait.clear();
                pendingFish.clear();
                pickedSpot = null;
                lblSpot.setText("No Spot picked");
                chosenPhoto = null;
                lblPhoto.setText("No photo chosen");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Trip");
                alert.setHeaderText(null);
                alert.setContentText("Trip was saved");
                alert.showAndWait();

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }

            catch (UncheckedIOException e)
            {
                showError("The trip could not be saved. Please try again.");
            }
        });


        // --------------------- EDITING A SAVED TRIP -------------------

        if (editingTrip != null)
        {
            lblTitle.setText("Edit Trip");
            btnSaveTrip.setText("Save Changes");

            txtLocation.setText(editingTrip.getLocation());
            datePicker.setValue(editingTrip.getDate());
            pendingFish.setAll(editingTrip.getFish());

            pickedSpot = editingTrip.getSpot();
            if (pickedSpot != null) lblSpot.setText("Spot picked");

            Button btnCancel = new Button("Cancel");
            btnCancel.setStyle("-fx-padding: 8 24;");
            btnCancel.setOnAction(actionEvent -> onEditDone.run());
            saveRow.getChildren().add(btnCancel);
        }

        //-----------------------   LAYOUT -----------------

        VBox fishBox = new VBox(10, lblFishTitle, fishRow, fishButtons, tblFish);
        fishBox.setStyle("-fx-background-color: white; -fx-border-color: lightgray; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10;");

        VBox layout = new VBox(10, lblTitle, tripRow, fishBox,spotRow ,lblError, saveRow);
        layout.setStyle("-fx-padding: 15;");
        layout.setAlignment(Pos.TOP_LEFT);
        return layout;
    }

    // Photos of fish that were taken off the trip aren't needed any more
    private void deleteRemovedPhotos(Trip changedTrip)
    {
        for (Fish fish : editingTrip.getFish())
        {
            if (fish.hasPhoto() && !changedTrip.getFish().contains(fish))
            {
                photoStore.delete(fish.getPhotoName());
            }
        }
    }

    private void showError(String message)
    {
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void hideError()
    {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
