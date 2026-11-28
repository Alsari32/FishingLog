import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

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
        DatePicker date = new DatePicker();

        Label lblSpecies = new Label("Species:");
        ComboBox<Species> cbSpecies = new ComboBox<>();
        cbSpecies.getItems().addAll(Species.values());

        Label lblWeight = new Label("Weight (lbs):");
        TextField txtWeight = new TextField();

        Label lblSize = new Label("Size (Inches):");
        TextField txtSize = new TextField();

        Label lblBait = new Label("Bait:");
        TextField txtBait = new TextField();

        Button btnAddFish = new Button("Add Fish");

        btnAddFish.setOnAction(event ->{

            try {

                Species species = cbSpecies.getValue();
                double weight = Double.parseDouble(txtWeight.getText().trim());
                double size = Double.parseDouble(txtSize.getText().trim());
                String bait = txtBait.getText();

                new Fish(species,weight,size,bait);
                System.out.println("Success");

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

        } );

        VBox layout = new VBox(5);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.getChildren().addAll(lblLocation, txtLocation,lblDate,date,lblSpecies,cbSpecies,
                lblWeight,txtWeight,lblSize,txtSize,lblBait,txtBait,btnAddFish
        );
        txtLocation.setMaxWidth(250);
        txtWeight.setMaxWidth(250);
        txtSize.setMaxWidth(250);
        txtBait.setMaxWidth(250);
        return layout;
    }
}

