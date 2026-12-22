package storage;

import model.Fish;
import model.Species;
import model.Spot;
import model.Trip;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.sql.PreparedStatement;
import java.sql.Types;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;

public class DatabaseLogStorage implements LogStorage
{
    private final String url;

    public DatabaseLogStorage(Path file)
    {
        this.url = "jdbc:sqlite:" + file;
    }

    @Override
    public void save(List<Trip> trips)
    {
        try (Connection connection = DriverManager.getConnection(url))
        {
            createTables(connection);
            connection.setAutoCommit(false);   // start a transaction

            try
            {
                deleteAll(connection);

                for (int i = 0; i < trips.size(); i++)
                {
                    int tripId = i + 1;
                    insertTrip(connection, tripId, trips.get(i));

                    for (Fish fish : trips.get(i).getFish())
                    {
                        insertFish(connection, tripId, fish);
                    }
                }

                connection.commit();
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new UncheckedIOException("Could not save your trips", new IOException(e));
        }
    }

    @Override
    public int addTrip(Trip trip)
    {
        try (Connection connection = DriverManager.getConnection(url))
        {
            createTables(connection);
            connection.setAutoCommit(false);   // start a transaction

            try
            {
                int tripId = nextTripId(connection);
                insertTrip(connection, tripId, trip);

                for (Fish fish : trip.getFish())
                {
                    insertFish(connection, tripId, fish);
                }
                connection.commit();
                return tripId;
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new UncheckedIOException("Could not save your trip", new IOException(e));
        }
    }

    @Override
    public void updateTrip(Trip trip)
    {
        try (Connection connection = DriverManager.getConnection(url))
        {
            createTables(connection);
            connection.setAutoCommit(false);   // start a transaction

            try
            {
                updateTripRow(connection, trip);

                // Swap this trip's old fish for its new ones
                deleteFish(connection, trip.getId());

                for (Fish fish : trip.getFish())
                {
                    insertFish(connection, trip.getId(), fish);
                }
                connection.commit();
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new UncheckedIOException("Could not save your changes", new IOException(e));
        }
    }

    @Override
    public void deleteTrip(int tripId)
    {
        try (Connection connection = DriverManager.getConnection(url))
        {
            createTables(connection);
            connection.setAutoCommit(false);   // start a transaction

            try
            {
                deleteFish(connection, tripId);
                deleteTripRow(connection, tripId);
                connection.commit();
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new UncheckedIOException("Could not delete your trip", new IOException(e));
        }
    }

    private int nextTripId(Connection connection) throws SQLException
    {
        try (Statement statement = connection.createStatement();
             ResultSet row = statement.executeQuery("SELECT MAX(id) FROM trips"))
        {
            row.next();
            return row.getInt(1) + 1;
        }
    }

    private void deleteAll(Connection connection) throws SQLException
    {
        try (Statement statement = connection.createStatement())
        {
            statement.execute("DELETE FROM fish");
            statement.execute("DELETE FROM trips");
        }
    }

    private void deleteTripRow(Connection connection, int tripId) throws SQLException
    {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM trips WHERE id = ?"))
        {
            statement.setInt(1, tripId);
            statement.executeUpdate();
        }
    }

    private void deleteFish(Connection connection, int tripId) throws SQLException
    {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM fish WHERE trip_id = ?"))
        {
            statement.setInt(1, tripId);
            statement.executeUpdate();
        }
    }

    private void updateTripRow(Connection connection, Trip trip) throws SQLException
    {
        String sql = "UPDATE trips SET location = ?, date = ?, latitude = ?, longitude = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, trip.getLocation());
            statement.setString(2, trip.getDate().toString());

            if (trip.hasSpot())
            {
                statement.setDouble(3, trip.getSpot().getLatitude());
                statement.setDouble(4, trip.getSpot().getLongitude());
            }
            else
            {
                statement.setNull(3, Types.REAL);
                statement.setNull(4, Types.REAL);
            }

            statement.setInt(5, trip.getId());

            if (statement.executeUpdate() == 0)
            {
                throw new SQLException("Trip " + trip.getId() + " is not in the database");
            }
        }
    }

    private void insertTrip(Connection connection, int tripId, Trip trip) throws SQLException
    {
        String sql = "INSERT INTO trips (id, location, date, latitude, longitude) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, tripId);
            statement.setString(2, trip.getLocation());
            statement.setString(3, trip.getDate().toString());

            if (trip.hasSpot())
            {
                statement.setDouble(4, trip.getSpot().getLatitude());
                statement.setDouble(5, trip.getSpot().getLongitude());
            }
            else
            {
                statement.setNull(4, Types.REAL);
                statement.setNull(5, Types.REAL);
            }

            statement.executeUpdate();
        }
    }

    private void insertFish(Connection connection, int tripId, Fish fish) throws SQLException
    {
        String sql = "INSERT INTO fish (trip_id, species, weight_lbs, size_inches, bait, photo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, tripId);
            statement.setString(2, fish.getSpecies().name());
            statement.setDouble(3, fish.getWeightLbs());
            statement.setDouble(4, fish.getSizeInches());
            statement.setString(5, fish.getBait());
            statement.setString(6, fish.getPhotoName());
            statement.executeUpdate();
        }
    }

    @Override
    public List<Trip> load()
    {
        List<Trip> loadedTrips = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url))
        {
            createTables(connection);

            try (Statement statement = connection.createStatement();
                 ResultSet rows = statement.executeQuery("SELECT * FROM trips ORDER BY id"))
            {
                while (rows.next())
                {
                    try
                    {
                        Trip trip = rowToTrip(rows);
                        loadFish(connection, rows.getInt("id"), trip);
                        loadedTrips.add(trip);
                    }
                    catch (RuntimeException e)
                    {
                        System.out.println("Bad trip was skipped " + e);
                    }
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("The database could not be loaded", e);
        }

        return loadedTrips;
    }

    private Trip rowToTrip(ResultSet row) throws SQLException
    {
        String location = row.getString("location");
        LocalDate date = LocalDate.parse(row.getString("date"));

        Spot spot = null;

        if (row.getObject("latitude") != null && row.getObject("longitude") != null)
        {
            spot = new Spot(row.getDouble("latitude"), row.getDouble("longitude"));
        }

        return new Trip(row.getInt("id"), location, date, spot);
    }

    private void loadFish(Connection connection, int tripId, Trip trip) throws SQLException
    {
        String sql = "SELECT * FROM fish WHERE trip_id = ? ORDER BY id";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, tripId);

            try (ResultSet rows = statement.executeQuery())
            {
                while (rows.next())
                {
                    Species species = Species.valueOf(rows.getString("species"));

                    trip.addFish(new Fish(species,
                            rows.getDouble("weight_lbs"),
                            rows.getDouble("size_inches"),
                            rows.getString("bait"),
                            rows.getString("photo")));
                }
            }
        }
    }

    private void createTables(Connection connection) throws SQLException
    {
        try (Statement statement = connection.createStatement())
        {
            statement.execute("CREATE TABLE IF NOT EXISTS trips ("
                    + "id INTEGER PRIMARY KEY, "
                    + "location TEXT NOT NULL, "
                    + "date TEXT NOT NULL, "
                    + "latitude REAL, "
                    + "longitude REAL)");

            statement.execute("CREATE TABLE IF NOT EXISTS fish ("
                    + "id INTEGER PRIMARY KEY, "
                    + "trip_id INTEGER NOT NULL REFERENCES trips(id), "
                    + "species TEXT NOT NULL, "
                    + "weight_lbs REAL NOT NULL, "
                    + "size_inches REAL NOT NULL, "
                    + "bait TEXT NOT NULL, "
                    + "photo TEXT)");
        }
    }
}