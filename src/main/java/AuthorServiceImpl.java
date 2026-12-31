import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class AuthorServiceImpl implements AuthorService{

    private static final String MOCK_BASE_URL = "https://jsonmock.hackerrank.com/api";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient;

    public AuthorServiceImpl(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public List<String> getAuthorHistory(String authorName) throws IOException, InterruptedException {
        if (authorName == null || authorName.isBlank()) {
            throw new IllegalArgumentException("Author name cannot be null or blank");
        }

        var historyList = new ArrayList<String>();
        var encoded = URLEncoder.encode(authorName, StandardCharsets.UTF_8);
        var articlesUsers = getJson(MOCK_BASE_URL + "/article_users?username=" + encoded).path("data");
        if (articlesUsers.isArray() || !articlesUsers.isEmpty()) {
            var about = articlesUsers.get(0).path("about").asText();
            if (!about.isBlank()) {
                historyList.add(about);
            }
        }

        int page = 1;
        var root = getJson(MOCK_BASE_URL + "/articles?author=" + encoded + "&page=" + page);
        var totalPages = root.get("total_pages").asInt();
        while (page++ <= totalPages) {
            var dataArray = root.path("data");
            for (var data : dataArray) {
                var title = data.path("title").asText("");
                var storyTitle = data.path("story_title").asText("");
                var addedTitle = title.isBlank() ? storyTitle : title;
                if (!addedTitle.isBlank()) {
                    historyList.add(addedTitle);
                }
            }
        }
        return historyList;
    }

    private JsonNode getJson(String s) throws IOException, InterruptedException {
        var httpRequest = HttpRequest.newBuilder(URI.create(s)).GET().build();
        var httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readTree(httpResponse.body());
    }
}
