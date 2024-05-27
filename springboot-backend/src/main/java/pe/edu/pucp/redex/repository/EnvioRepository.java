package pe.edu.pucp.redex.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Envio;

import java.util.Optional;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Integer> {
    @Query(
        value = "select * from envio e where e.id_envio = :idEnvio",
        nativeQuery = true
    )
    Optional<Envio> getDetallesXId(int idEnvio);

    @Query(value = "SELECT MAX(e.idEnvio) FROM Envio e")
    Integer findLastEnvioId();
}
