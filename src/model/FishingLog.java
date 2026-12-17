package model;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.ArrayList;
import storage.LogStorage;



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

    private void dataValidation(LogStorage storage)
    {
        if(storage == null) throw new IllegalArgumentException("Storage is missing");
    }

    public void addTrip(Trip newTrip)
    {
        if(newTrip == null) throw new IllegalArgumentException("Trip is missing");
        trips.add(newTrip);

        try {
            storage.save(List.copyOf(trips));
        }
        catch (UncheckedIOException e)
        {
            trips.remove(newTrip);
            throw e;
        }

    }

    public List<Trip> getAllTrips()
    {
        return List.copyOf(trips);
    }

    public void load()
    {
        trips.clear();
        trips.addAll(storage.load());
    }

}
