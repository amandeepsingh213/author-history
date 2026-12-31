import java.io.IOException;
import java.net.http.HttpClient;

public class Main {

    public static void main(String[] args) throws IOException, InterruptedException {
        var authorService = new AuthorServiceImpl(HttpClient.newHttpClient());
        authorService.getAuthorHistory("olalonde").forEach(System.out::println);
    }
}
