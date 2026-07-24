package groupe2.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Endpoint utilise par le HEALTHCHECK Docker et le pipeline CI. */
@RestController
@RequestMapping("/api/health")
public class HealthRestController {

    @GetMapping
    public Map<String, String> health() {
        return Map.of("status", "UP", "application", "gestion_g2_spring_mvc");
    }
}
