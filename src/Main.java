import java.nio.file.Path;
import java.time.LocalDate;

public class Main{
    public static void main(String[] args)
    {
        InMemoryLogStorage storage = new InMemoryLogStorage();

        FishingLog fishingLog = new FishingLog(storage);

        Stats stat = new Stats(fishingLog);

        System.out.println(stat.totalFish());//First test No trips

        Trip trip = new Trip("isle", LocalDate.of(2025, 10, 10));
        fishingLog.addTrip(trip);
        System.out.println(stat.totalFish());//Second Test One trip No Fish

        Species[] allSpecies = Species.values();
        Fish fish = new Fish(allSpecies[7],200,55,"worm");
        trip.addFish(fish);
        System.out.println(stat.totalFish());//Third Test One trip One Fish

        Trip trip1 = new Trip("park saint", LocalDate.of(2025, 10, 10));
        Fish fish1 = new Fish(allSpecies[4],200,55,"worm");
        trip1.addFish(fish1);
        fishingLog.addTrip(trip1);
        System.out.println(stat.totalFish());//Fourth Test Second Trip One Fish

    }
}