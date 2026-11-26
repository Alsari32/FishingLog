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

    private void dataValidation(FishingLog fishingLog)
    {
        if(fishingLog == null) throw new IllegalArgumentException("Fishing log is null");
    }
}
