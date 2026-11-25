import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;
import com.google.gson.*;
import java.nio.file.Path;

public class JsonLogStorage implements LogStorage
{
    private final Path file;

    public JsonLogStorage(Path file)
    {
        this.file = file;
    }

    @Override
    public List<Trip> load() {
        return List.of();
    }

    @Override
    public void save(List<Trip> trips) {
        JsonArray allTrips = new JsonArray();

        for(Trip trip : trips )
        {
            allTrips.add(tripToJson(trip));

        }

        String text = new Gson().toJson(allTrips);

        try
        {
            Files.writeString(file,text);

        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not save your trips", e);
        }

    }

    private JsonObject fishToJson(Fish fish) {
        JsonObject fishObject = new JsonObject();

        fishObject.addProperty("species", fish.getSpecies().name());
        fishObject.addProperty("weightLbs", fish.getWeightLbs());
        fishObject.addProperty("sizeInches", fish.getSizeInches());
        fishObject.addProperty("bait", fish.getBait());

        return fishObject;

    }

    private JsonObject tripToJson(Trip trip)
    {
        JsonObject tripObject = new JsonObject();

        tripObject.addProperty("location", trip.getLocation());
        tripObject.addProperty("date", trip.getDate().toString());

        JsonArray allFish = new JsonArray();

        for(Fish fish : trip.getFish() )
        {
            allFish.add(fishToJson(fish));
        }

        tripObject.add("fish",allFish);

        return tripObject;
    }
}
