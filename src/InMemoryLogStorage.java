import java.util.List;

public class InMemoryLogStorage implements LogStorage{

    @Override
    public List<Trip> load() {
        return List.of();
    }

    @Override
    public void save(List<Trip> trips) {

    }
}
