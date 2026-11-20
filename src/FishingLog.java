import java.util.List;
import java.util.ArrayList;

public class FishingLog
{
    private final List<Trip> trips;
    private final LogStorage storage;

    public FishingLog(LogStorage storage)
    {
        dataValidation(storage);

        this.trips = new ArrayList<>();
        this.storage = storage;
    }

    public void addTrip(Trip newTrip)
    {
        if(newTrip == null) throw new IllegalArgumentException("Trip is missing");
        trips.add(newTrip);
        storage.Save(List.copyOf(trips));
    }

    public void load()
    {
        trips.clear();
        trips.addAll(storage.Load());
    }

    public List<Trip> getAllTrips()
    {
        return List.copyOf(trips);
    }

    private void dataValidation(LogStorage storage)
    {
        if(storage == null) throw new IllegalArgumentException("Storage is missing");
    }

}
