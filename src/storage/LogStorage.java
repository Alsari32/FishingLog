package storage;
import java.util.List;
import model.Trip;
public interface LogStorage
{
    void save(List<Trip> trips);

    List<Trip> load();

    void addTrip(Trip trip);

}
