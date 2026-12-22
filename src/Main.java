import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.nio.file.Path;
import model.*;
import screens.*;
import storage.*;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        LogStorage storage = new DatabaseLogStorage(Path.of("fishinglog.db"));
        FishingLog fishingLog = new FishingLog(storage);
        PhotoStore photoStore = new PhotoStore(Path.of("photos"));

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
        AddTripScreen addTripScreen = new AddTripScreen(fishingLog, photoStore);
        MyTripScreen myTripScreen = new MyTripScreen(fishingLog, photoStore);
        StatsScreen statsScreen = new StatsScreen(stats,fishingLog);

        VBox addTripView = addTripScreen.getView();
        VBox myTripView = myTripScreen.getView();
        VBox statsView = statsScreen.getView();

        // Layout and navigation
        BorderPane root = new BorderPane();

        Button btnAddTrip = new Button("Add Trip");
        Button btnMyTrips = new Button("My Trips");
        Button btnStats = new Button("Stats");
        btnAddTrip.setPrefSize(120, 32);
        btnMyTrips.setPrefSize(120, 32);
        btnStats.setPrefSize(120, 32);

        String buttonStyle = "-fx-background-color: white; -fx-font-weight: bold; "
                + "-fx-border-color: lightgray; -fx-border-radius: 5; -fx-background-radius: 5;";
        btnAddTrip.setStyle(buttonStyle);
        btnMyTrips.setStyle(buttonStyle);
        btnStats.setStyle(buttonStyle);

        HBox navBar = new HBox(12, btnAddTrip, btnMyTrips, btnStats);
        navBar.setStyle("-fx-background-color: #e5e7eb; -fx-padding: 10 15;");
        root.setTop(navBar);


        root.setCenter(addTripView);

        btnAddTrip.setOnAction(e -> root.setCenter(addTripView));


        btnMyTrips.setOnAction(e -> {
            myTripScreen.refresh();
            root.setCenter(myTripView);
        });

        // Editing opens its own copy of the form, then goes back to My Trips
        myTripScreen.setOnEdit(trip -> {
            AddTripScreen editScreen = new AddTripScreen(fishingLog, photoStore, trip, btnMyTrips::fire);
            root.setCenter(editScreen.getView());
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