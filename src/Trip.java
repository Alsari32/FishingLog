import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Trip
{
    private final String location;
    private final LocalDate date;
    private final List<Fish> fish;


    public Trip(String location, LocalDate date) {

        dataValidation(location,date);

        this.location = location.strip();
        this.date = date;
        this.fish = new ArrayList<>();

    }

    private void dataValidation(String location, LocalDate date)
    {
        if(location == null || location.isBlank() ) throw new IllegalArgumentException("Enter valid location");
        if(date == null) throw new IllegalArgumentException("Date is missing");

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
}
