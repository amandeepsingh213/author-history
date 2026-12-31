import java.io.IOException;
import java.util.List;

public interface AuthorService {

    List<String> getAuthorHistory(String authorName) throws IOException, InterruptedException;
}
