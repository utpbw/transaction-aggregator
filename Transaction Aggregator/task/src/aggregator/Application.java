package aggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Entry point and REST controller for the transaction aggregator service. */
@SpringBootApplication
@RestController
public class Application {

    private static final String SERVER_1 = "http://localhost:8888";
    private static final String SERVER_2 = "http://localhost:8889";

    private final RestTemplate restTemplate = new RestTemplate();

    /** Fetches transactions for the given account from both data servers, merges, and sorts by timestamp descending. */
    @GetMapping("/aggregate")
    public List<Transaction> aggregate(@RequestParam String account) {
        var url = "/transactions?account=" + account;
        var type = new ParameterizedTypeReference<List<Transaction>>() {};

        var resp1 = restTemplate.exchange(SERVER_1 + url, HttpMethod.GET, null, type);
        var resp2 = restTemplate.exchange(SERVER_2 + url, HttpMethod.GET, null, type);

        var combined = new ArrayList<Transaction>();
        if (resp1.getBody() != null) combined.addAll(resp1.getBody());
        if (resp2.getBody() != null) combined.addAll(resp2.getBody());

        combined.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return combined;
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
