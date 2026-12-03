package cl.teqmed.teqruta.costos.repository;

import cl.teqmed.teqruta.costos.model.CalculoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CalculoRegistroRepository extends JpaRepository<CalculoRegistro, Long> {
    Optional<CalculoRegistro> findByUuid(String uuid);
}
