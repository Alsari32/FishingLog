import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
        } catch (IllegalStateException e)
        {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not load your trips: " + e.getMessage());
            alert.showAndWait();
            return;
        }

        AddTripScreen tripScreen = new AddTripScreen(fishingLog);


        VBox root = tripScreen.getView();
        Scene scene = new Scene(root, 800, 600);

        stage.setTitle("Fishing Log");
        stage.setScene(scene);
        stage.show();
    }
}