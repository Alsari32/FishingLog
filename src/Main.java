import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.nio.file.Path;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        JsonLogStorage storage = new JsonLogStorage(Path.of("log.json"));
        FishingLog fishingLog = new FishingLog(storage);

        try {
            fishingLog.load();
        } catch (IllegalStateException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not load your trips: " + e.getMessage());
            alert.showAndWait();
            return;
        }

        Stats stats = new Stats(fishingLog);

        // Screens
        AddTripScreen addTripScreen = new AddTripScreen(fishingLog);
        MyTripScreen myTripScreen = new MyTripScreen(fishingLog);
        StatsScreen statsScreen = new StatsScreen(stats);

        VBox addTripView = addTripScreen.getView();
        VBox myTripView = myTripScreen.getView();
        VBox statsView = statsScreen.getView();

        // Layout and navigation
        BorderPane root = new BorderPane();

        Button btnAddTrip = new Button("Add Trip");
        Button btnMyTrips = new Button("My Trips");
        Button btnStats = new Button("Stats");
        root.setTop(new HBox(btnAddTrip, btnMyTrips, btnStats));

        root.setCenter(new Label("Screen one"));

        btnAddTrip.setOnAction(e -> root.setCenter(addTripView));


        btnMyTrips.setOnAction(e -> {
            myTripScreen.refresh();
            root.setCenter(myTripView);
        });

        btnStats.setOnAction(e -> {
            statsScreen.refresh();
            root.setCenter(statsView);
        });

        // Window
        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Fishing Log");
        stage.setScene(scene);
        stage.show();
    }
}