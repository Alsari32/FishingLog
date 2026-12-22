package storage;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JsonLogStorageTest
{
    @TempDir
    Path folder;

    private Path file;
    private FishingLog log;

    // The first trip can't be read, and none have ids, like a file from an older version
    @BeforeEach
    void openOldFile() throws IOException
    {
        file = folder.resolve("test.json");
        Files.writeString(file, """
                [
                  {"location": "Unreadable", "date": "not a date", "fish": []},
                  {"location": "Lake Erie", "date": "2026-06-01", "fish": []},
                  {"location": "Detroit River", "date": "2026-06-02", "fish": []}
                ]
                """);
        log = openLog();
    }

    @Test
    void addingATripKeepsATripTheAppCannotRead() throws IOException
    {
        Trip erie = log.getAllTrips().get(0);
        log.addTrip(new Trip("Lake Huron", erie.getDate(), null));

        assertEquals(List.of("Lake Erie", "Detroit River", "Lake Huron"), locations(openLog()));
        assertTrue(Files.readString(file).contains("Unreadable"));
    }

    @Test
    void editAndDeleteChangeOnlyTheChosenTrips() throws IOException
    {
        Trip erie = log.getAllTrips().get(0);
        Trip river = log.getAllTrips().get(1);

        log.deleteTrip(erie);
        log.updateTrip(new Trip(river.getId(), "Lake Huron", river.getDate(), null));

        assertEquals(List.of("Lake Huron"), locations(log));
        assertEquals(List.of("Lake Huron"), locations(openLog()));
        assertTrue(Files.readString(file).contains("Unreadable"));
    }

    private FishingLog openLog()
    {
        FishingLog newLog = new FishingLog(new JsonLogStorage(file));
        newLog.load();
        return newLog;
    }

    private List<String> locations(FishingLog log)
    {
        return log.getAllTrips().stream().map(Trip::getLocation).toList();
    }
}
