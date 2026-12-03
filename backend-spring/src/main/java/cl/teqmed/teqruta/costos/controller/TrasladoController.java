package cl.teqmed.teqruta.costos.controller;

import cl.teqmed.teqruta.costos.dto.CalculoResponse;
import cl.teqmed.teqruta.costos.dto.TrasladoRequest;
import cl.teqmed.teqruta.costos.service.CostoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/traslados")
public class TrasladoController {
    private final CostoService service;

    public TrasladoController(CostoService service) {
        this.service = service;
    }

    @PostMapping("/calcular")
    public CalculoResponse calcular(@Valid @RequestBody TrasladoRequest request) {
        return service.calcular(request);
    }

    @GetMapping("/{uuid}")
    public CalculoResponse buscar(@PathVariable String uuid) {
        return service.buscar(uuid);
    }

    @GetMapping
    public List<CalculoResponse> listar() {
        return service.listar();
    }
}
