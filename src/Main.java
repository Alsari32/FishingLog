import java.nio.file.Path;
import java.time.LocalDate;

public class Main{
    public static void main(String[] args)
    {
        JsonLogStorage storage = new JsonLogStorage(Path.of("log.json"));

        FishingLog fishingLog = new FishingLog(storage);


        try {
            fishingLog.load();
        }
        catch (RuntimeException e)
        {
            System.out.println(e.getMessage());
            return;
        }

        Species[] allSpecies = Species.values();

        Fish fish = new Fish(allSpecies[7],200,55,"worm");

        Trip trip = new Trip("isle", LocalDate.of(2025, 10, 10));
        trip.addFish(fish);

        fishingLog.addTrip(trip);

        for (Trip t : fishingLog.getAllTrips())
        {
            // print this trip's location and date
            System.out.println(t.getLocation());
            System.out.println(t.getDate());


            for (Fish f : t.getFish())
            {
                System.out.println(f);
            }
        }

        System.out.println(fishingLog.getAllTrips().size());

    }
}