package model;
import java.util.LinkedHashMap;
import java.util.Map;


public class Stats
{
    private final FishingLog fishingLog;

    public Stats(FishingLog fishingLog)
    {
        dataValidation(fishingLog);
        this.fishingLog = fishingLog;
    }

    public int totalFish()
    {
        int count = 0;

        for(Trip t : fishingLog.getAllTrips())
        {
            count += t.getFishCount();
        }

        return count;
    }

    public String bestLocation()
    {
        Map<String, Integer> counts = new LinkedHashMap<>();   // blank paper


        for(Trip t : fishingLog.getAllTrips())
        {
            String place = t.getLocation().toLowerCase();
            int soFar = counts.getOrDefault(place,0);//find the value next to the key
            counts.put(place,soFar + t.getFishCount());
        }
        String bestLocation = null;
        int bestCount = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet())
        {
            String name = entry.getKey();    // left column
            int amount = entry.getValue();   // right column

            if(amount > bestCount)
            {
                bestCount = amount;
                bestLocation = name;
            }
        }
        return bestLocation;
    }

    public String bestBait()
    {
        Map<String, Integer> counts = new LinkedHashMap<>();

        for(Trip t : fishingLog.getAllTrips())
        {
            for(Fish f : t.getFish())
            {
                String bait = f.getBait().toLowerCase();
                int soFar = counts.getOrDefault(bait,0);
                counts.put(bait,soFar + 1);
            }
        }

        String bestBait = null;
        int bestCount = 0;

        for(Map.Entry<String, Integer> entry : counts.entrySet())
        {
            String name = entry.getKey();
            int amount = entry.getValue();

            if(amount > bestCount)
            {
                bestCount = amount;
                bestBait = name;
            }
        }
        return bestBait;

    }

    private void dataValidation(FishingLog fishingLog)
    {
        if(fishingLog == null) throw new IllegalArgumentException("Fishing log is null");
    }
}
