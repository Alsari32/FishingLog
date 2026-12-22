package model;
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

        // Storage goes first. If it fails, the list stays as it was.
        int id = storage.addTrip(newTrip);
        trips.add(newTrip.withId(id));
    }

    // Replaces the saved trip that has the same id
    public void updateTrip(Trip changedTrip)
    {
        int index = findTrip(changedTrip);

        storage.updateTrip(changedTrip);
        trips.set(index, changedTrip);
    }

    public void deleteTrip(Trip trip)
    {
        int index = findTrip(trip);

        storage.deleteTrip(trip.getId());
        trips.remove(index);
    }

    private int findTrip(Trip trip)
    {
        if(trip == null) throw new IllegalArgumentException("Trip is missing");

        for (int i = 0; i < trips.size(); i++)
        {
            if (trips.get(i).getId() == trip.getId()) return i;
        }

        throw new IllegalArgumentException("Trip is not in the log");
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
