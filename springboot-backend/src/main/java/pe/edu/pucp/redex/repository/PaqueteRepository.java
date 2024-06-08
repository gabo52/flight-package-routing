package pe.edu.pucp.redex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Paquete;

import java.util.List;

@Repository
public interface PaqueteRepository extends JpaRepository<Paquete, Integer> {
    @Query(value = "SELECT p FROM Paquete p WHERE p.estado = 'Planificado'",
    nativeQuery = false)
    List<Paquete> listarPlanificados();
}
