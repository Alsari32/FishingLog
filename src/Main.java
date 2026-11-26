import java.nio.file.Path;
import java.time.LocalDate;

public class Main{
    public static void main(String[] args)
    {
        InMemoryLogStorage storage = new InMemoryLogStorage();

        FishingLog fishingLog = new FishingLog(storage);

        Stats stat = new Stats(fishingLog);

        System.out.println(stat.bestLocation());//First test No trips---------------------------------------

        Trip trip = new Trip("isle", LocalDate.of(2025, 10, 10));
        fishingLog.addTrip(trip);
        System.out.println(stat.bestLocation());//Second Test One trip No Fish---------------------------------------

        Species[] allSpecies = Species.values();
        Fish fish = new Fish(allSpecies[7],200,55,"worm");
        trip.addFish(fish);
        System.out.println(stat.bestLocation());//Third Test One trip One Fish---------------------------------------

        Trip trip1 = new Trip("Lake saint Clair", LocalDate.of(2025, 10, 10));
        Fish fish1 = new Fish(allSpecies[4],200,55,"worm");
        trip1.addFish(fish1);
        fishingLog.addTrip(trip1);
        System.out.println(stat.bestLocation());//Fourth Test Second Trip One Fish---------------------------------------it will print isle because its a tie

        Trip trip2 = new Trip("lake saint Clair", LocalDate.of(2025, 10, 10));
        Fish fish2 = new Fish(allSpecies[4],200,55,"worm");
        trip2.addFish(fish2);
        fishingLog.addTrip(trip1);
        System.out.println(stat.bestLocation());//Fifth Test third Trip One Fish---------------------------------------
    }
}