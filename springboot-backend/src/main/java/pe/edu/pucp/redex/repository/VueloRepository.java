package pe.edu.pucp.redex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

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
}
