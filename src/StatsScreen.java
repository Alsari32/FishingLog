import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StatsScreen
{
    private final Stats stats;
    private final Label lblTotalFish = new Label("Total fish");

    public StatsScreen(Stats stats)
    {
        this.stats = stats;
    }

    public void refresh()
    {
        lblTotalFish.setText("Total fish " + stats.totalFish());

    }

    public VBox getView()
    {
        Label lblStats = new Label("Stats");
        lblStats.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblStats.setCache(false);

        refresh();



        // ----------------------- Detail box layout ---------------------

        VBox detailsBox = new VBox(5);
        detailsBox.setStyle("-fx-border-color: gray; -fx-padding: 10;");
        detailsBox.getChildren().addAll(
        );


        //-----------------------   LAYOUT -----------------

        VBox layout = new VBox(5);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.getChildren().addAll(
                lblStats,lblTotalFish
        );

        return layout;
    }
}
