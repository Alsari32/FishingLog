package storage;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseLogStorageTest
{
    // JUnit makes a new empty folder for each test, so the real database is never touched
    @TempDir
    Path folder;

    private Path file;
    private FishingLog log;

    @BeforeEach
    void openEmptyLog()
    {
        file = folder.resolve("test.db");
        log = openLog();
    }

    // The bug: adding a trip used to delete every row and write back only the trips
    // the app had loaded, so a trip it couldn't read was erased for good.
    @Test
    void addingATripKeepsATripTheAppCannotRead() throws SQLException
    {
        log.addTrip(trip("Lake Erie"));
        log.addTrip(trip("Unreadable"));
        makeUnreadable("Unreadable");

        log = openLog();
        assertEquals(1, log.getAllTrips().size());   // the unreadable trip was skipped

        log.addTrip(trip("Detroit River"));

        assertEquals(3, count("SELECT COUNT(*) FROM trips"));
    }

    @Test
    void savedTripComesBackTheSame()
    {
        Trip trip = new Trip("Lake Erie", LocalDate.of(2026, 6, 1), new Spot(41.7, -83.2));
        trip.addFish(new Fish(Species.values()[0], 4.5, 18, "Minnow", "walleye.jpg"));
        log.addTrip(trip);

        Trip loaded = openLog().getAllTrips().get(0);

        assertEquals("Lake Erie", loaded.getLocation());
        assertEquals(LocalDate.of(2026, 6, 1), loaded.getDate());
        assertEquals(41.7, loaded.getSpot().getLatitude());
        assertEquals(-83.2, loaded.getSpot().getLongitude());

        Fish fish = loaded.getFish().get(0);
        assertEquals(Species.values()[0], fish.getSpecies());
        assertEquals(4.5, fish.getWeightLbs());
        assertEquals(18, fish.getSizeInches());
        assertEquals("Minnow", fish.getBait());
        assertEquals("walleye.jpg", fish.getPhotoName());
    }

    @Test
    void editingATripChangesOnlyThatTrip()
    {
        log.addTrip(tripWithFish("Lake Erie", "Minnow"));
        log.addTrip(tripWithFish("Detroit River", "Worm"));

        Trip old = log.getAllTrips().get(0);
        Trip changed = new Trip(old.getId(), "Lake Huron", LocalDate.of(2026, 7, 4), new Spot(44, -82));
        changed.addFish(fish("Jig"));
        changed.addFish(fish("Spoon"));
        log.updateTrip(changed);

        // The open app and the database should both show the change
        for (FishingLog current : List.of(log, openLog()))
        {
            List<Trip> trips = current.getAllTrips();
            assertEquals(2, trips.size());

            assertEquals("Lake Huron", trips.get(0).getLocation());
            assertEquals(LocalDate.of(2026, 7, 4), trips.get(0).getDate());
            assertEquals(44, trips.get(0).getSpot().getLatitude());
            assertEquals(List.of("Jig", "Spoon"), baits(trips.get(0)));

            assertEquals("Detroit River", trips.get(1).getLocation());
            assertEquals(List.of("Worm"), baits(trips.get(1)));
        }
    }

    @Test
    void deletingATripRemovesOnlyThatTripAndItsFish() throws SQLException
    {
        log.addTrip(tripWithFish("Lake Erie", "Minnow"));
        log.addTrip(tripWithFish("Detroit River", "Worm"));

        log.deleteTrip(log.getAllTrips().get(0));

        for (FishingLog current : List.of(log, openLog()))
        {
            assertEquals(1, current.getAllTrips().size());
            assertEquals("Detroit River", current.getAllTrips().get(0).getLocation());
            assertEquals(List.of("Worm"), baits(current.getAllTrips().get(0)));
        }

        assertEquals(1, count("SELECT COUNT(*) FROM fish"));
    }

    // The unreadable trip is first, so list positions and database ids don't line up
    @Test
    void editAndDeleteLeaveATripTheAppCannotReadAlone() throws SQLException
    {
        log.addTrip(tripWithFish("Unreadable", "Minnow"));
        log.addTrip(trip("Lake Erie"));
        log.addTrip(trip("Detroit River"));
        makeUnreadable("Unreadable");
        log = openLog();

        Trip erie = log.getAllTrips().get(0);
        log.updateTrip(new Trip(erie.getId(), "Lake Huron", erie.getDate(), null));
        log.deleteTrip(log.getAllTrips().get(1));

        assertEquals(2, count("SELECT COUNT(*) FROM trips"));
        assertEquals(1, count("SELECT COUNT(*) FROM trips WHERE location = 'Unreadable'"));
        assertEquals(1, count("SELECT COUNT(*) FROM trips WHERE location = 'Lake Huron'"));
        assertEquals(1, count("SELECT COUNT(*) FROM fish"));
    }

    @Test
    void failedEditChangesNothing() throws SQLException
    {
        log.addTrip(tripWithFish("Lake Erie", "Minnow"));

        // Makes the database refuse new fish, which happens halfway through the edit
        runSql("CREATE TRIGGER no_fish BEFORE INSERT ON fish BEGIN SELECT RAISE(ABORT, 'test'); END");

        Trip changed = new Trip(log.getAllTrips().get(0).getId(), "Lake Huron", LocalDate.of(2026, 7, 4), null);
        changed.addFish(fish("Jig"));

        assertThrows(UncheckedIOException.class, () -> log.updateTrip(changed));

        for (FishingLog current : List.of(log, openLog()))
        {
            assertEquals("Lake Erie", current.getAllTrips().get(0).getLocation());
            assertEquals(List.of("Minnow"), baits(current.getAllTrips().get(0)));
        }
    }

    @Test
    void failedDeleteKeepsTheTrip() throws SQLException
    {
        log.addTrip(tripWithFish("Lake Erie", "Minnow"));
        runSql("CREATE TRIGGER no_delete BEFORE DELETE ON trips BEGIN SELECT RAISE(ABORT, 'test'); END");

        assertThrows(UncheckedIOException.class, () -> log.deleteTrip(log.getAllTrips().get(0)));

        for (FishingLog current : List.of(log, openLog()))
        {
            assertEquals(1, current.getAllTrips().size());
            assertEquals(List.of("Minnow"), baits(current.getAllTrips().get(0)));
        }
    }

    // ---------------- HELPERS ----------------------

    // Opening the log again is like closing and restarting the app
    private FishingLog openLog()
    {
        FishingLog newLog = new FishingLog(new DatabaseLogStorage(file));
        newLog.load();
        return newLog;
    }

    private Trip trip(String location)
    {
        return new Trip(location, LocalDate.of(2026, 6, 1), null);
    }

    private Trip tripWithFish(String location, String bait)
    {
        Trip trip = trip(location);
        trip.addFish(fish(bait));
        return trip;
    }

    private Fish fish(String bait)
    {
        return new Fish(Species.values()[0], 4.5, 18, bait, null);
    }

    private List<String> baits(Trip trip)
    {
        return trip.getFish().stream().map(Fish::getBait).toList();
    }

    private void makeUnreadable(String location) throws SQLException
    {
        runSql("UPDATE trips SET date = 'not a date' WHERE location = '" + location + "'");
    }

    private void runSql(String sql) throws SQLException
    {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
             Statement statement = connection.createStatement())
        {
            statement.execute(sql);
        }
    }

    private int count(String sql) throws SQLException
    {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
             Statement statement = connection.createStatement();
             ResultSet row = statement.executeQuery(sql))
        {
            row.next();
            return row.getInt(1);
        }
    }
}
