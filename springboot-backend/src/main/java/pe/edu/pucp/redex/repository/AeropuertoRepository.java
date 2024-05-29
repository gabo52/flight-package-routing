package pe.edu.pucp.redex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AeropuertoRepository extends JpaRepository<Aeropuerto, Integer> {
    List<Aeropuerto> findByActivoTrue();


    //List<Aeropuerto> findByHoraSalidaOrigenGreatherThanEqualAndHoraSalidaOrigenLessThanEqual(LocalDateTime horaMin, LocalDateTime horaMax);
}
