package pe.edu.pucp.redex.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.dto.Envios.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.Envios.PaginaEnviosDTO;
import pe.edu.pucp.redex.dto.Envios.TrayectoriasEnviosDTO;
import pe.edu.pucp.redex.dto.Estadisticas.EnvioResumido;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Integer> {
    @Query(
        value = "select * from envio e where e.id_envio = :idEnvio",
        nativeQuery = true
    )
    Optional<Envio> getDetallesXId(int idEnvio);

    @Query(value = "SELECT exv.id_vuelo as idVuelo, " +
            "ao.id_aeropuerto as idAeropuertoOrigen, ao.nombre as ciudadOrigen, ao.horario as zonaHorariaOrigen, " +
            "ad.id_aeropuerto as idAeropuertoDestino, ad.nombre as ciudadDestino, ad.horario as zonaHorariaDestino, " +
            "v.hora_gmt_salida as horaSalida, v.hora_gmt_llegada as horaLlegada, '-' as estado, " +
            "cast(v.capacidad_disponible as float) / cast(v.capacidad_total as float)*100 as porcentajeDisponibilidad " +
            "FROM envio_x_vuelo exv " +
            "LEFT JOIN vuelo v ON exv.id_vuelo = v.id_vuelo " +
            "LEFT JOIN aeropuerto ao ON ao.id_aeropuerto = v.origen " +
            "LEFT JOIN aeropuerto ad ON ad.id_aeropuerto = v.destino " +
            "WHERE exv.id_envio = :id", nativeQuery = true)
    List<DetalleEnvioDTO> listarDetalleEnvioDTOxID(int id);

    @Query("SELECT e FROM Envio e WHERE e.horaRealSalidaOrigen >= :inicio AND e.horaRealSalidaOrigen <= :fin AND e.estado = 'No Planificado'")
    List<Envio> traerxHora(LocalDateTime inicio, LocalDateTime fin);

    List<Envio> findByHoraRealSalidaOrigenBetween(LocalDateTime horaIni, LocalDateTime horaFin);


    @Query("SELECT e FROM Envio e WHERE e.horaRealSalidaOrigen < ?1 AND e.estado = 'Planificado' AND e.activo = TRUE AND e.horaRealLlegadaDestino >= ?1 " +
            "ORDER BY e.horaRealSalidaOrigen")
    List<Envio> findByHoraRealSalidaOrigenBefore(@Param("horaFin") LocalDateTime horaFin);


    @Query("SELECT e FROM Envio e WHERE e.horaRealSalidaOrigen < ?1 AND e.estado = 'Pendiente' AND e.activo = TRUE " +
            "ORDER BY e.horaRealSalidaOrigen")
    List<Envio> findByHoraRealSalidaOrigenBeforeAndEstadoEquals(LocalDateTime horaFin);

    @Query("SELECT e FROM Envio e WHERE e.horaRealSalidaOrigen > ?1 AND e.horaRealSalidaOrigen < ?2 AND e.estado = 'Pendiente' AND e.activo = TRUE " +
            "ORDER BY e.horaRealSalidaOrigen")
    List<Envio> findByHoraRealSalidaOrigenBeforeAndEstadoEqualsV2(LocalDateTime horaIni, LocalDateTime horaFin);

    @Query(value = "SELECT DISTINCT exv.id_vuelo as idVuelo, ao.nombre as nombreOrigen, ao.pais as paisOrigen, " +
            "ao.codigo as codigoOrigen, ao.latitud as latitudOrigen, ao.longitud as longitudOrigen,  " +
            "ad.nombre as nombreDestino, ad.pais as paisDestino, ad.codigo as codigoDestino, " +
            "ad.latitud as latitudDestino, ad.longitud as longitudDestino, v.hora_gmt_salida as inicio, " +
            "v.hora_gmt_llegada as fin, ao.id_aeropuerto as idAeropuertoOrigen, ad.id_aeropuerto as idAeropuertoDestino, " +
            "v.capacidad_total as capacidadTotal, v.capacidad_disponible as capacidadTotalDisponible " +
            "FROM envio_x_vuelo exv LEFT JOIN vuelo v ON exv.id_vuelo = v.id_vuelo " +
            "LEFT JOIN aeropuerto ao ON v.origen = ao.id_aeropuerto " +
            "LEFT JOIN aeropuerto ad ON v.destino = ad.id_aeropuerto" + EN_VUELO, nativeQuery = true)
    List<TrayectoriasEnviosDTO> listarTrayectoriasXEnvios(LocalDateTime desde, LocalDateTime hasta);

    /** Condición para los vuelos que están en el aire en algún momento del periodo. Un límite null no filtra. */
    String EN_VUELO = " WHERE (:hasta IS NULL OR v.hora_gmt_salida <= :hasta) AND (:desde IS NULL OR v.hora_gmt_llegada >= :desde)";

    @Query(value = "SELECT DISTINCT exv.id_vuelo as idVuelo, ao.nombre as nombreOrigen, ao.pais as paisOrigen, " +
            "ao.codigo as codigoOrigen, ao.latitud as latitudOrigen, ao.longitud as longitudOrigen,  " +
            "ad.nombre as nombreDestino, ad.pais as paisDestino, ad.codigo as codigoDestino, " +
            "ad.latitud as latitudDestino, ad.longitud as longitudDestino, v.hora_gmt_salida as inicio, " +
            "v.hora_gmt_llegada as fin, ao.id_aeropuerto as idAeropuertoOrigen, ad.id_aeropuerto as idAeropuertoDestino, " +
            "v.capacidad_total as capacidadTotal, v.capacidad_disponible as capacidadTotalDisponible " +
            "FROM envio_x_vuelo exv LEFT JOIN vuelo v ON exv.id_vuelo = v.id_vuelo " +
            "LEFT JOIN aeropuerto ao ON v.origen = ao.id_aeropuerto " +
            "LEFT JOIN aeropuerto ad ON v.destino = ad.id_aeropuerto",
            nativeQuery = true)
    Page<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosPag(Pageable pageable);

    Optional<Envio> findFirstByEstadoAndActivoTrueOrderByHoraRealSalidaOrigen(String estado);

    Optional<Envio> findFirstByNumeroTrackingAndActivoTrue(String numeroTracking);

    List<Envio> findTop5ByActivoTrueOrderByIdEnvioDesc();

    @Query("SELECT COUNT(e) FROM Envio e WHERE e.estado = 'Planificado' AND e.activo = TRUE " +
            "AND e.horaRealSalidaOrigen >= :desde AND e.horaRealLlegadaDestino <= :hasta")
    long contarEntregados(LocalDateTime desde, LocalDateTime hasta);

    @Query(value = "SELECT new pe.edu.pucp.redex.dto.Envios.PaginaEnviosDTO$Fila(e.idEnvio, o.continente, o.nombre, " +
            "d.continente, d.nombre, e.horaCreacion, e.estado) FROM Envio e JOIN e.aeropuertoOrigen o JOIN e.aeropuertoDestino d " +
            "WHERE e.activo = TRUE",
            countQuery = "SELECT COUNT(e) FROM Envio e WHERE e.activo = TRUE")
    Page<PaginaEnviosDTO.Fila> listarFilas(Pageable pageable);

    long countByEstadoAndActivoTrue(String estado);

    @Query("SELECT COUNT(e) FROM Envio e WHERE e.estado = 'Planificado' AND e.activo = TRUE " +
            "AND e.horaRealSalidaOrigen <= :ahora AND e.horaRealLlegadaDestino > :ahora")
    long contarEnCurso(LocalDateTime ahora);

    @Query("SELECT new pe.edu.pucp.redex.dto.Estadisticas.EnvioResumido(e.estado, e.motivoRechazo, e.numeroPaquetes, e.horaRealSalidaOrigen, " +
            "e.horaRealLlegadaDestino, e.aeropuertoOrigen.idAeropuerto, e.aeropuertoDestino.idAeropuerto) FROM Envio e " +
            "WHERE e.activo = TRUE AND e.horaRealSalidaOrigen >= :inicio AND e.horaRealSalidaOrigen < :fin")
    List<EnvioResumido> resumirEntre(LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT DISTINCT e.motivoRechazo FROM Envio e WHERE e.estado = 'Rechazado' AND e.activo = TRUE " +
            "AND e.horaRealSalidaOrigen BETWEEN :fechaIni AND :fechaFin")
    List<MotivoRechazo> buscarMotivosRechazo(LocalDateTime fechaIni, LocalDateTime fechaFin);

    @Modifying
    @Query(value = "DELETE FROM envio_x_vuelo", nativeQuery = true)
    void eliminarRutas();

    List<Envio> findByEstadoAndHoraRealSalidaOrigenBetween(String estado, LocalDateTime fechaIni, LocalDateTime fechaFin);


    @Query("SELECT e FROM Envio e WHERE e.horaRealSalidaOrigen < :horaFin AND e.estado = 'Planificado' AND e.activo = TRUE AND e.horaRealLlegadaDestino >= :horaFin " +
            "ORDER BY e.horaRealSalidaOrigen DESC")
    Page<Envio> findByHoraRealSalidaOrigenBeforeV2(@Param("horaFin") LocalDateTime horaFin, Pageable pageable);
}
