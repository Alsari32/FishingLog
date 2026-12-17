package model;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class Trip
{
    private final String location;
    private final LocalDate date;
    private final List<Fish> fish;
    private final Spot spot;


    public Trip(String location, LocalDate date, Spot spot) {

        dataValidation(location,date);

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
