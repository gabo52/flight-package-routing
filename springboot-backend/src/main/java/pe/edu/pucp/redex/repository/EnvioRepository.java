package pe.edu.pucp.redex.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Envio;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Integer> {
}
