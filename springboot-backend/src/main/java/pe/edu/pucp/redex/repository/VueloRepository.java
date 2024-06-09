package pe.edu.pucp.redex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.VueloDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VueloRepository extends JpaRepository<Vuelo, Integer> {
//    @Query("SELECT v FROM Vuelo v WHERE v.horaSalida > :horaSalida AND v.horaLlegada < :horaLlegada")
//    List<Vuelo> findVuelosBetweenDates(@Param("horaSalida") LocalDateTime horaSalida,
//                                       @Param("horaLlegada") LocalDateTime horaLlegada);
    List<Vuelo> findByHoraSalidaAfterAndHoraLlegadaBefore(LocalDateTime horaSalida, LocalDateTime horaLlegada);
    List<Vuelo> findByHoraSalidaGreaterThanEqualAndHoraLlegadaLessThanEqual(LocalDateTime horaSalida, LocalDateTime horaLlegada);

    Optional<Vuelo> findByIdVueloAndActivoTrue(int id);

    @Query(value = "SELECT v.id_vuelo as idVuelo, " +
            "ao.nombre as ciudadOrigen, ao.longitud as longitudOrigen, ao.latitud as latitudOrigen, " +
            "ad.nombre as ciudadDestino, ad.longitud as longitudDestino, ad.latitud as latitudDestino, " +
            "v.hora_gmt_salida as inicio, v.hora_gmt_llegad as fin " +
            "FROM vuelo v " +
            "LEFT JOIN aeropuerto ao ON ao.id_aeropuerto = v.origen " +
            "LEFT JOIN aeropuerto ad ON ad.id_aeropuerto = v.destino " +
            "WHERE v.activo = 1", nativeQuery = true)
    List<VueloDTO> findVuelosDTO();

}
