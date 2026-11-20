import java.util.List;

public interface LogStorage
{
    void Save(List<Trip> trips);

    List<Trip> Load();

}
