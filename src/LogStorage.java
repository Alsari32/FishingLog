import java.util.List;

public interface LogStorage
{
    void save(List<Trip> trips);

    List<Trip> load();

}
