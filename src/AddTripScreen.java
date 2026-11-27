import javafx.geometry.Pos;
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

        VBox layout = new VBox(5);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.getChildren().addAll(lblLocation, txtLocation,lblDate,date);
        txtLocation.setMaxWidth(250);
        return layout;
    }
}

