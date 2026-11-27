package com.example.guardian;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findByEstadoInOrderByFechaHoraDesc(List<String> estados);
    Optional<Alerta> findFirstByMotociclistaAndEstadoInOrderByFechaHoraDesc(Usuario motociclista, List<String> estados);
}