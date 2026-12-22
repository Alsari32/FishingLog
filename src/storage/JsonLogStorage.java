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
        List<Trip> loadedTrips = new ArrayList<>();

        try
        {
            for (JsonElement element : readTrips())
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

    // Every trip in the file, including ones that can't be turned into a Trip
    private JsonArray readTrips() throws IOException
    {
        if(!Files.exists(file))
        {
            return new JsonArray();
        }

        JsonArray allTrips = JsonParser.parseString(Files.readString(file)).getAsJsonArray();

        // Files from older versions have no ids, so number those trips here
        int nextId = nextTripId(allTrips);

        for (JsonElement element : allTrips)
        {
            if (element.isJsonObject() && idOf(element) == 0)
            {
                element.getAsJsonObject().addProperty("id", nextId);
                nextId++;
            }
        }

        return allTrips;
    }

    private int nextTripId(JsonArray allTrips)
    {
        int highest = 0;

        for (JsonElement element : allTrips)
        {
            highest = Math.max(highest, idOf(element));
        }

        return highest + 1;
    }

    // 0 means the trip has no id
    private int idOf(JsonElement element)
    {
        if (!element.isJsonObject() || !element.getAsJsonObject().has("id")) return 0;

        try
        {
            return element.getAsJsonObject().get("id").getAsInt();
        }
        catch (RuntimeException e)
        {
            return 0;
        }
    }

    private int findTrip(JsonArray allTrips, int tripId)
    {
        for (int i = 0; i < allTrips.size(); i++)
        {
            if (idOf(allTrips.get(i)) == tripId) return i;
        }

        return -1;
    }

    private void writeTrips(JsonArray allTrips) throws IOException
    {
        Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(allTrips));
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

        Trip trip = new Trip(idOf(tripObject), location, date, spot);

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
    public int addTrip(Trip trip)
    {
        try
        {
            JsonArray allTrips = readTrips();
            int tripId = nextTripId(allTrips);

            allTrips.add(tripToJson(trip.withId(tripId)));
            writeTrips(allTrips);
            return tripId;
        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not save your trip", e);
        }
    }

    @Override
    public void updateTrip(Trip trip)
    {
        try
        {
            JsonArray allTrips = readTrips();
            int index = findTrip(allTrips, trip.getId());

            if (index == -1) throw new IOException("Trip " + trip.getId() + " is not in the file");

            allTrips.set(index, tripToJson(trip));
            writeTrips(allTrips);
        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not save your changes", e);
        }
    }

    @Override
    public void deleteTrip(int tripId)
    {
        try
        {
            JsonArray allTrips = readTrips();
            int index = findTrip(allTrips, tripId);

            if (index != -1)
            {
                allTrips.remove(index);
                writeTrips(allTrips);
            }
        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not delete your trip", e);
        }
    }

    @Override
    public void save(List<Trip> trips) {
        JsonArray allTrips = new JsonArray();

        for(Trip trip : trips )
        {
            allTrips.add(tripToJson(trip));

        }

        try
        {
            //creates log.json
            writeTrips(allTrips);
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

        // A trip that was never saved has no id to write
        if (trip.getId() != 0)
        {
            tripObject.addProperty("id", trip.getId());
        }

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
