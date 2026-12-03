package cl.teqmed.teqruta.costos.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    @GetMapping
    public Map<String, String> estado() {
        return Map.of("estado", "OK", "servicio", "teqruta-costos", "version", "1.0.0");
    }
}
