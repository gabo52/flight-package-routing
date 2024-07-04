package pe.edu.pucp.redex.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface AeropuertoRepository extends JpaRepository<Aeropuerto, Integer> {
    List<Aeropuerto> findByActivoTrue();

    @Query(value = "SELECT a.id_aeropuerto, a.nombre, ac.hora,a.capacidad_total_almacen, ac.capacidad_usada " +
            "FROM Aeropuerto a " +
            "LEFT JOIN aeropuerto_capacidades ac ON a.id_aeropuerto = ac.id_aeropuerto " +
            "AND (ac.hora BETWEEN :desde AND :hasta) ", nativeQuery = true)
    List<Object[]> listarAeropuertosConCapacidadesEntreHoras(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query(value = "SELECT a.id_aeropuerto, a.nombre, ac.hora, a.capacidad_total_almacen, ac.capacidad_usada " +
            "FROM Aeropuerto a " +
            "LEFT JOIN aeropuerto_capacidades ac ON a.id_aeropuerto = ac.id_aeropuerto " +
            "AND (ac.hora BETWEEN :desde AND :hasta) " +
            "ORDER BY a.id_aeropuerto ",
            nativeQuery = true)
    Page<Object[]> listarAeropuertosConCapacidadesEntreHorasPag(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta, Pageable pageable);


    @Query(value = "SELECT a.id_aeropuerto, a.nombre, ac.hora,a.capacidad_total_almacen, ac.capacidad_usada, a.pais, a.latitud, a.longitud " +
            "FROM Aeropuerto a " +
            "LEFT JOIN aeropuerto_capacidades ac ON a.id_aeropuerto = ac.id_aeropuerto " +
            "AND (ac.hora BETWEEN :desde AND :hasta) ", nativeQuery = true)
    List<Object[]> listarAeropuertosConCapacidadesEntreHorasV2(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Modifying
    @Transactional
    @Query("UPDATE Aeropuerto a SET a.activo = false WHERE a.idAeropuerto = :idAeropuerto")
    void setActivoFalse(@Param("idAeropuerto") int idAeropuerto);
/*Funciones a eliminar*/
/*
@Query(value = "SELECT ac.id_aeropuerto as idAeropuerto, ac.capacidad_usada as capacidadUsada, ac.hora as hora, " +
        "a.capacidad_total_almacen as capacidadTotal, a.nombre || ' - ' || a.pais AS nombreAeropuerto " +
        "FROM aeropuerto_capacidades ac " +
        "LEFT JOIN aeropuerto a ON a.id_aeropuerto = ac.id_aeropuerto " +
        "WHERE ac.id_aeropuerto = :idAeropuerto",
        nativeQuery = true)
List<AeropuertoCapacidadDTO> findCapacidadesByAeropuertoId(int idAeropuerto);
*/

}
