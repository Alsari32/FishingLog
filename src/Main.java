import java.nio.file.Path;
import java.time.LocalDate;

public class Main{
    public static void main(String[] args)
    {
        JsonLogStorage storage = new JsonLogStorage(Path.of("log.json"));

        FishingLog fishingLog = new FishingLog(storage);

        Stats stat = new Stats(fishingLog);


    }
}