import java.util.List;

public class InMemoryLogStorage implements LogStorage{

    @Override
    public List<Trip> Load() {
        return List.of();
    }

    @Override
    public void Save(List<Trip> trips) {

    }
}
