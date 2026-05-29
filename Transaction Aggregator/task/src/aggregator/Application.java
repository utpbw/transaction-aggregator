package aggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

/** Entry point and REST controller for the transaction aggregator service. */
@SpringBootApplication
@RestController
public class Application {

    private final RestTemplate restTemplate = new RestTemplate();

    /** Forwards a ping to the data server and returns its plain-text reply. */
    @GetMapping("/aggregate")
    public String aggregate() {
        return restTemplate.getForObject("http://localhost:8889/ping", String.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
