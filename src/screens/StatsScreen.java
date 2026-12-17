package screens;
import model.*;
import com.gluonhq.maps.MapView;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class StatsScreen
{
    private final Stats stats;
    private final FishingLog fishingLog;
    private final DotLayer dotLayer = new DotLayer();
    private final Label lblTotalFish = new Label();
    private final Label lblBestLocation = new Label();
    private final Label lblBestBait = new Label();

    public StatsScreen(Stats stats, FishingLog fishingLog)
    {
        this.stats = stats;
        this.fishingLog = fishingLog;
    }

    public void refresh()
    {
        lblTotalFish.setText(String.valueOf(stats.totalFish()));

        String location = stats.bestLocation();
        if (location == null)
        {
            lblBestLocation.setText("No catches yet");
        }
        else
        {
            lblBestLocation.setText(location);
        }

        String bait = stats.bestBait();
        if (bait == null)
        {
            lblBestBait.setText("No catches yet");
        }
        else
        {
            lblBestBait.setText(bait);
        }

        dotLayer.showTrips(fishingLog.getAllTrips());
    }

    public VBox getView()
    {
        Label lblStats = new Label("Stats");
        lblStats.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // ----------------------- Cards ---------------------

        VBox totalCard = makeCard("Total fish", lblTotalFish, "caught on all trips");
        VBox locationCard = makeCard("Best location", lblBestLocation, "most fish caught here");
        VBox baitCard = makeCard("Best bait", lblBestBait, "caught the most fish");

        HBox cards = new HBox(15, totalCard, locationCard, baitCard);

        // -------------------------- MAP -------------------------
        System.setProperty("http.agent", "FishingLog/1.0 (github.com/Alsari32/FishingLog)");
        MapView map = new MapView();
        map.setZoom(12);
        map.setCenter(42.32, -83.18);
        map.addLayer(dotLayer);

        Label lblCredit = new Label("© OpenStreetMap contributors");
        lblCredit.setStyle("-fx-background-color: white; -fx-padding: 2 6;");

        StackPane mapLayout = new StackPane(map, lblCredit);
        StackPane.setAlignment(lblCredit, Pos.BOTTOM_RIGHT);

        map.addEventHandler(MouseEvent.MOUSE_DRAGGED,
                e -> Platform.runLater(() -> map.getScene().getRoot().requestLayout()));

        //-----------------------   LAYOUT -----------------

        VBox layout = new VBox(15);
        layout.setStyle("-fx-padding: 15;");
        layout.setAlignment(Pos.TOP_LEFT);
        layout.getChildren().addAll(lblStats, cards,mapLayout);

        refresh();

        return layout;
    }

    // Builds one card: title on top, big value in the middle, small text under it
    private VBox makeCard(String title, Label lblValue, String subtitle)
    {
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-text-fill: gray;");
        lblTitle.setMaxWidth(Double.MAX_VALUE);   // full width, so the text sits on the left

        lblValue.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblValue.setWrapText(true);               // long names go to a second line
        lblValue.setTextAlignment(TextAlignment.CENTER);

        Label lblSubtitle = new Label(subtitle);
        lblSubtitle.setStyle("-fx-text-fill: gray;");

        VBox card = new VBox(10, lblTitle, lblValue, lblSubtitle);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(240, 150);
        card.setStyle("-fx-background-color: white; -fx-border-color: lightgray; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 12;");
        return card;
    }
}