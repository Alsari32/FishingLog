import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;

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

        VBox layout = new VBox(5);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.getChildren().addAll(lblLocation, txtLocation,lblDate,date,lblSpecies,cbSpecies,
                lblWeight,txtWeight,lblSize,txtSize,lblBait,txtBait
        );
        txtLocation.setMaxWidth(250);
        txtWeight.setMaxWidth(250);
        txtSize.setMaxWidth(250);
        txtBait.setMaxWidth(250);
        return layout;
    }
}

