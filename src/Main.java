import java.time.LocalDate;

public class Main{
    public static void main(String[] args)
    {
        InMemoryLogStorage inMemoryLogStorage = new InMemoryLogStorage();

        FishingLog fishingLog = new FishingLog(inMemoryLogStorage);

        fishingLog.load();

        Trip trip = new Trip("isle", LocalDate.of(2026, 11, 19));

        fishingLog.addTrip(trip);

        System.out.println(fishingLog.getAllTrips().size());

    }
}