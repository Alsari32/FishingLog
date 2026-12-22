package model;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class Trip
{
    private final int id;           // 0 until the trip has been saved
    private final String location;
    private final LocalDate date;
    private final List<Fish> fish;
    private final Spot spot;


    // A new trip that hasn't been saved yet
    public Trip(String location, LocalDate date, Spot spot) {
        this(0, location, date, spot);
    }

    // A saved trip, which has an id from storage
    public Trip(int id, String location, LocalDate date, Spot spot) {

        dataValidation(location,date);

        this.id = id;
        this.location = location.strip();
        this.date = date;
        this.fish = new ArrayList<>();
        this.spot = spot;

    }


    private void dataValidation(String location, LocalDate date)
    {
        if(location == null || location.isBlank() ) throw new IllegalArgumentException("Enter valid location");
        if(date == null) throw new IllegalArgumentException("Date is missing");
        if(date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date can't be in the future");
    }

    public void addFish(Fish newFish)
    {
        if(newFish == null) throw new IllegalArgumentException("Fish is missing");
        fish.add(newFish);
    }

    // The same trip, with the id that storage gave it
    public Trip withId(int newId)
    {
        Trip copy = new Trip(newId, location, date, spot);
        copy.fish.addAll(fish);
        return copy;
    }

    public int getId(){return id;}

    public String getLocation(){return location;}

    public LocalDate getDate() {return date;}

    public int getFishCount(){return fish.size();}

    public List<Fish> getFish()
    {
        return List.copyOf(fish);
    }

    public Spot getSpot() {return spot;}

    public boolean hasSpot(){return spot !=null;}
}
