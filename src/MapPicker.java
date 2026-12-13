import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MapPicker
{
    private Spot pickedSpot;

    public Spot pickSpot()
    {
        // tell OpenStreetMap which app is asking
        System.setProperty("http.agent", "FishingLog/1.0 (github.com/Alsari32/FishingLog)");

        MapView map = new MapView();
        map.setZoom(12);
        map.setCenter(42.32, -83.18);

        Label lblCredit = new Label("© OpenStreetMap contributors");
        lblCredit.setStyle("-fx-background-color: white; -fx-padding: 2 6;");


        StackPane layout = new StackPane(map, lblCredit);
        StackPane.setAlignment(lblCredit, Pos.BOTTOM_RIGHT);


        Stage stage = new Stage();
        stage.setTitle("Pick a spot");
        stage.setScene(new Scene(layout, 700, 500));
        stage.initModality(Modality.APPLICATION_MODAL);


        map.setOnMouseClicked(e -> {
            if (e.isStillSincePress())
            {
                MapPoint point = map.getMapPosition(e.getX(), e.getY());
                pickedSpot = new Spot(point.getLatitude(),point.getLongitude());
                stage.close();
            }
        });

        stage.showAndWait();

        return pickedSpot;
    }
}