import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.UncheckedIOException;
import java.time.LocalDate;

public class AddTripScreen
{
    private final FishingLog fishingLog;

    public AddTripScreen(FishingLog fishingLog)
    {
        this.fishingLog = fishingLog;
    }

    public VBox getView()
    {
        Label lblLocation = new Label("Location");
        TextField txtLocation = new TextField();

        Label lblDate = new Label("Date");
        DatePicker datePicker = new DatePicker();

        Label lblSpecies = new Label("Species:");
        ComboBox<Species> cbSpecies = new ComboBox<>();
        cbSpecies.getItems().addAll(Species.values());

        Label lblWeight = new Label("Weight (lbs):");
        TextField txtWeight = new TextField();

        Label lblSize = new Label("Size (Inches):");
        TextField txtSize = new TextField();

        Label lblBait = new Label("Bait:");
        TextField txtBait = new TextField();

        //----------- Buttons --------------------

        Button btnAddFish = new Button("Add Fish");

        Button btnRemoveFish = new Button("Remove Fish");

        Button btnSaveTrip = new Button("Save Trip");



        // ---------------- TABLE ----------------------

        ObservableList<Fish> pendingFish = FXCollections.observableArrayList();
        TableView<Fish> tblFish = new TableView<>(pendingFish);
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


        // --------------------- ADD FISH BUTTON -------------------

        btnAddFish.setOnAction(event ->{

            try {

                Species species = cbSpecies.getValue();
                double weight = Double.parseDouble(txtWeight.getText().trim());
                double size = Double.parseDouble(txtSize.getText().trim());
                String bait = txtBait.getText();

                Fish fish = new Fish(species,weight,size,bait);
                pendingFish.add(fish);

            } catch (NumberFormatException e)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Weight and size must be a numbers");
                alert.showAndWait();
            }
            catch (IllegalArgumentException e)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        });

        // --------------------- Remove FISH BUTTON -------------------

        btnRemoveFish.setOnAction(event ->{

            Fish selectedFish = tblFish.getSelectionModel().getSelectedItem();

            if(selectedFish!= null)
            {
                pendingFish.remove(selectedFish);
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Select a fish to remove");
                alert.showAndWait();
            }
        });

        // --------------------- SAVE TRIP BUTTON -------------------

        btnSaveTrip.setOnAction(actionEvent -> {

            try {
                String location = txtLocation.getText();
                LocalDate date = datePicker.getValue();

                Trip trip = new Trip(location, date);

                for (Fish f : pendingFish) {
                    trip.addFish(f);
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

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Trip");
                alert.setHeaderText(null); // Hides the large header area for a cleaner look
                alert.setContentText("Trip was saved");
                alert.showAndWait();

            } catch (IllegalArgumentException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }

            catch (UncheckedIOException e)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("The trip could not be saved. Please try again.");
                alert.showAndWait();
            }
        });


        //-----------------------   LAYOUT -----------------

        VBox layout = new VBox(5);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.getChildren().addAll(lblLocation, txtLocation,lblDate,datePicker,lblSpecies,cbSpecies,
                lblWeight,txtWeight,lblSize,txtSize,lblBait,
                txtBait,btnAddFish,btnRemoveFish,btnSaveTrip,tblFish
        );
        txtLocation.setMaxWidth(250);
        txtWeight.setMaxWidth(250);
        txtSize.setMaxWidth(250);
        txtBait.setMaxWidth(250);
        return layout;
    }
}

