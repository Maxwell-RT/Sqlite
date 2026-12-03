package cl.teqmed.teqruta.costos.controller;

import cl.teqmed.teqruta.costos.dto.CatalogoDto;
import cl.teqmed.teqruta.costos.service.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {
    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping
    public CatalogoDto obtener() {
        return service.obtener();
    }

    @PutMapping
    public ResponseEntity<Void> reemplazar(@Valid @RequestBody CatalogoDto catalogo) {
        service.reemplazar(catalogo);
        return ResponseEntity.noContent().build();
    }
}
