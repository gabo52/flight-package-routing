package pe.edu.pucp.redex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.dto.AeropuertoCapacidadDTO;
import pe.edu.pucp.redex.dto.AeropuertoDTO;
import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface AeropuertoRepository extends JpaRepository<Aeropuerto, Integer> {
    List<Aeropuerto> findByActivoTrue();

    //List<Aeropuerto> findByAlmacenamientoPorIntervalo_HoraBetween(LocalDateTime horaMin, LocalDateTime horaMax);

    @Query(value = "SELECT ac.id_aeropuerto as idAeropuerto, ac.capacidad_usada as capacidadUsada, ac.hora as hora, " +
            "a.capacidad_total_almacen as capacidadTotal, a.nombre || ' - ' || a.pais AS nombreAeropuerto " +
            "FROM aeropuerto_capacidades ac " +
            "LEFT JOIN aeropuerto a ON a.id_aeropuerto = ac.id_aeropuerto " +
            "WHERE ac.id_aeropuerto = :idAeropuerto",
            nativeQuery = true)
    List<AeropuertoCapacidadDTO> findCapacidadesByAeropuertoId(int idAeropuerto);



    @Query(value = "SELECT a.id_aeropuerto, a.nombre, ac.hora,a.capacidad_total_almacen, ac.capacidad_usada " +
            "FROM Aeropuerto a " +
            "LEFT JOIN aeropuerto_capacidades ac ON a.id_aeropuerto = ac.id_aeropuerto " +
            "AND (ac.hora BETWEEN :desde AND :hasta) ", nativeQuery = true)
    List<Object[]> listarAeropuertosConCapacidadesEntreHoras(@Param("desde") LocalDateTime desde,
                                                                   @Param("hasta") LocalDateTime hasta);

}
