package search;
import model.Spot;
import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class MapSearch
{
    private static final String SWITCH_URL = "https://raw.githubusercontent.com/Alsari32/FishingLog/main/search-url.txt";
    private final HttpClient client = HttpClient.newHttpClient();
    private static long lastRequestTime;
    private static final Map<String, Spot> savedSearches = new HashMap<>();


    public Spot search(String placeName) throws IOException, InterruptedException
    {
        String key = placeName.strip().toLowerCase();

        if (savedSearches.containsKey(key))
        {
            return savedSearches.get(key);
        }

        String query = URLEncoder.encode(placeName, StandardCharsets.UTF_8);
        String baseUrl = readSearchUrl();

        if (baseUrl.equalsIgnoreCase("off"))
        {
            throw new SearchOffException();
        }

        String address = baseUrl + query + "&format=jsonv2&limit=1";


        HttpRequest request = HttpRequest.newBuilder(URI.create(address))
                .header("User-Agent", "FishingLog/1.0 (github.com/Alsari32/FishingLog)")
                .timeout(Duration.ofSeconds(10))
                .build();

        long wait = lastRequestTime + 1000 - System.currentTimeMillis();

        if(wait > 0)
        {
            Thread.sleep(wait);
        }
        lastRequestTime = System.currentTimeMillis();


        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200)
        {
            throw new IOException("Search failed: " + response.statusCode());
        }

        JsonArray results = JsonParser.parseString(response.body()).getAsJsonArray();

        if (results.isEmpty())
        {
            savedSearches.put(key, null);   // remember that nothing was found
            return null;
        }

        JsonObject first = results.get(0).getAsJsonObject();
        double latitude = first.get("lat").getAsDouble();
        double longitude = first.get("lon").getAsDouble();

        Spot spot = new Spot(latitude, longitude);
        savedSearches.put(key, spot);
        return spot;
    }

    private String readSearchUrl() throws IOException, InterruptedException
    {
        HttpRequest request = HttpRequest.newBuilder(URI.create(SWITCH_URL))
                .timeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200)
        {
            throw new IOException("Couldn't read the search switch: " + response.statusCode());
        }

        return response.body().strip();
    }
}