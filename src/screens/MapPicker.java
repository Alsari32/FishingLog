package screens;
import model.*;
import search.*;
import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MapPicker
{
    private Spot pickedSpot;
    private final MapSearch mapSearch = new MapSearch();

    public Spot pickSpot()
    {
        // tell OpenStreetMap which app is asking
        System.setProperty("http.agent", "FishingLog/1.0 (github.com/Alsari32/FishingLog)");

        Label lblSearch = new Label("Location");
        Label lblError = new Label();
        TextField txtSearch = new TextField();
        Button btnSearch = new Button("Search");
        String buttonStyle = "-fx-background-color: white; -fx-font-weight: bold; "
                + "-fx-border-color: lightgray; -fx-border-radius: 5; -fx-background-radius: 5;";
        String labelStyle = "-fx-text-fill: red;";

        btnSearch.setStyle(buttonStyle);
        lblError.setStyle(labelStyle);

        HBox searchBox = new HBox(10, lblSearch, txtSearch, btnSearch,lblError);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setStyle("-fx-padding: 8;");

        MapView map = new MapView();
        map.setZoom(12);
        map.setCenter(42.32, -83.18);

        Label lblCredit = new Label("© OpenStreetMap contributors");
        lblCredit.setStyle("-fx-background-color: white; -fx-padding: 2 6;");

        StackPane layout = new StackPane(map, lblCredit);      // only the map and credit
        StackPane.setAlignment(lblCredit, Pos.BOTTOM_RIGHT);

        BorderPane root = new BorderPane();
        root.setTop(searchBox);
        root.setCenter(layout);

        Stage stage = new Stage();
        stage.setTitle("Pick a spot");
        stage.setScene(new Scene(root, 700, 500));             // root, not layout
        stage.initModality(Modality.APPLICATION_MODAL);


        btnSearch.setOnAction(e -> {
            if(txtSearch.getText().isBlank()) {return;}

            String placeName = txtSearch.getText();

            Task<Spot> task = new Task<Spot>()
            {
                @Override
                protected Spot call() throws Exception
                {
                    return mapSearch.search(placeName);
                }
            };

            task.setOnSucceeded(event -> {

                btnSearch.setDisable(false);

                Spot found = task.getValue();

                if (found != null)
                {
                    map.setCenter(0, 0);
                    map.setCenter(found.getLatitude(), found.getLongitude());
                    lblError.setText("");
                }
                else
                    lblError.setText("Location not found");
            });

            task.setOnFailed(event -> {
                btnSearch.setDisable(false);
                Throwable ex = task.getException();

                if (ex instanceof SearchOffException)
                    lblError.setText(ex.getMessage());
                else
                    lblError.setText("Couldn't reach search. Check your internet.");
            });

            btnSearch.setDisable(true);
            lblError.setText("Searching...");

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();

        });

        txtSearch.setOnAction(e -> btnSearch.fire());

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