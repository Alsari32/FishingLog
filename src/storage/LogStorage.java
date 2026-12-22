package storage;
import java.util.List;
import model.Trip;
public interface LogStorage
{
    void save(List<Trip> trips);

    List<Trip> load();

    // Returns the id the saved trip was given
    int addTrip(Trip trip);

    // Replaces the saved trip that has the same id
    void updateTrip(Trip trip);

    void deleteTrip(int tripId);

}
