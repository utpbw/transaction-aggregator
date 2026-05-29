package aggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Entry point and REST controller for the transaction aggregator service. */
@SpringBootApplication
@RestController
@EnableCaching
public class Application {

    private static final String SERVER_1 = "http://localhost:8888";
    private static final String SERVER_2 = "http://localhost:8889";
    private static final int MAX_RETRIES = 5;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Fetches transactions for the given account from both data servers, merges, and sorts by timestamp descending.
     * Results are cached so slow or repeated requests are served instantly after the first fetch.
     */
    @GetMapping("/aggregate")
    @Cacheable("transactions")
    public List<Transaction> aggregate(@RequestParam String account) {
        var url1 = SERVER_1 + "/transactions?account=" + account;
        var url2 = SERVER_2 + "/transactions?account=" + account;

        var future1 = CompletableFuture.supplyAsync(() -> fetchWithRetry(url1));
        var future2 = CompletableFuture.supplyAsync(() -> fetchWithRetry(url2));

        CompletableFuture.allOf(future1, future2).join();

        var combined = new ArrayList<Transaction>();
        combined.addAll(future1.join());
        combined.addAll(future2.join());
        combined.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return combined;
    }

    /** Retries the GET request up to MAX_RETRIES times when the server responds with 529 or 503. */
    private List<Transaction> fetchWithRetry(String url) {
        var type = new ParameterizedTypeReference<List<Transaction>>() {};
        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                var response = restTemplate.exchange(url, HttpMethod.GET, null, type);
                return response.getBody() != null ? response.getBody() : List.of();
            } catch (HttpStatusCodeException e) {
                int code = e.getStatusCode().value();
                if (code == 503 || code == 529) continue;
                throw e;
            }
        }
        return List.of();
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
