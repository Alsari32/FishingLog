package screens;
import model.*;
import com.gluonhq.maps.MapLayer;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class DotLayer extends MapLayer
{
    private final Map<Circle, Spot> dots = new HashMap<>();


    public void showTrips(List<Trip> trips)
    {
        dots.clear();              // forget the old pairs
        getChildren().clear();     // take the old circles off the layer

        for (Trip t : trips)
        {
            if (t.hasSpot())       // skip trips without a spot
            {
                Circle dot = new Circle(5, Color.RED);
                dots.put(dot, t.getSpot());
                getChildren().add(dot);
            }
        }

        markDirty();
    }


    @Override
    protected void layoutLayer()
    {
        for (Map.Entry<Circle, Spot> entry : dots.entrySet())
        {
            Circle dot = entry.getKey();
            Spot spot = entry.getValue();

            Point2D point = getMapPoint(spot.getLatitude(), spot.getLongitude());

            if (point != null)
            {
                dot.setTranslateX(point.getX());
                dot.setTranslateY(point.getY());
            }
        }


    }
}