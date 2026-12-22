package storage;
import model.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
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
    public List<Trip> load()
    {
        if(!Files.exists(file))
        {
            return List.of();
        }

        List<Trip> loadedTrips = new ArrayList<>();

        try
        {
            String text = Files.readString(file);

            JsonArray allTrips = JsonParser.parseString(text).getAsJsonArray();

            for (JsonElement element : allTrips)
            {
                try
                {
                    JsonObject tripObject = element.getAsJsonObject();
                    Trip trip = jsonToTrip(tripObject);
                    loadedTrips.add(trip);

                } catch (RuntimeException e)
                {
                    System.out.println("Bad trip was skipped " + e);
                }


            }

        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not load your trips", e);
        }

        catch (RuntimeException e)
        {
            throw new IllegalStateException("log.json is damaged and could not be loaded", e);
        }

        return loadedTrips;

    }

    private Fish jsonToFish(JsonObject fishObject)
    {
        String speciesName = fishObject.get("species").getAsString();
        Species species = Species.valueOf(speciesName);

        double weightLbs = fishObject.get("weightLbs").getAsDouble();
        double sizeInches = fishObject.get("sizeInches").getAsDouble();
        String bait = fishObject.get("bait").getAsString();
        String photoName = null;

        if (fishObject.has("photo"))
        {
            photoName = fishObject.get("photo").getAsString();
        }

        return new Fish(species,weightLbs,sizeInches,bait,photoName);
    }

    private Trip jsonToTrip(JsonObject tripObject)
    {

        String location = tripObject.get("location").getAsString();

        String dateText = tripObject.get("date").getAsString();
        LocalDate date = LocalDate.parse(dateText);

        Spot spot = null;

        if(tripObject.has("latitude") && tripObject.has("longitude"))
        {
            double latitude = tripObject.get("latitude").getAsDouble();
            double longitude = tripObject.get("longitude").getAsDouble();

            spot = new Spot(latitude,longitude);
        }

        Trip trip = new Trip(location, date,spot);

        JsonArray fishArray = tripObject.get("fish").getAsJsonArray();

        for (JsonElement element : fishArray)
        {
            JsonObject fishObject = element.getAsJsonObject();
            Fish fish = jsonToFish(fishObject);
            trip.addFish(fish);
        }

        return trip;
    }

    @Override
    public void addTrip(Trip trip)
    {
        List<Trip> trips = new ArrayList<>(load());
        trips.add(trip);
        save(trips);
    }

    @Override
    public void save(List<Trip> trips) {
        JsonArray allTrips = new JsonArray();

        for(Trip trip : trips )
        {
            allTrips.add(tripToJson(trip));

        }


           String text = new GsonBuilder().setPrettyPrinting().create().toJson(allTrips);

        try
        {
            //creates log.json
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

        if (fish.hasPhoto())
        {
            fishObject.addProperty("photo", fish.getPhotoName());
        }

        return fishObject;

    }

    private JsonObject tripToJson(Trip trip)
    {
        JsonObject tripObject = new JsonObject();

        tripObject.addProperty("location", trip.getLocation());
        tripObject.addProperty("date", trip.getDate().toString());

        if(trip.hasSpot())
        {
            tripObject.addProperty("latitude",trip.getSpot().getLatitude());
            tripObject.addProperty("longitude",trip.getSpot().getLongitude());

        }

        JsonArray allFish = new JsonArray();

        for(Fish fish : trip.getFish() )
        {
            allFish.add(fishToJson(fish));
        }

        tripObject.add("fish",allFish);

        return tripObject;
    }
}
