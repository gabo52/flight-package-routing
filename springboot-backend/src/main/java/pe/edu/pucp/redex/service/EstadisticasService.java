package pe.edu.pucp.redex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.Estadisticas.EnvioResumido;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Almacen;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Dia;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Ocupacion;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Ruta;
import pe.edu.pucp.redex.dto.Estadisticas.ResumenDTO;
import pe.edu.pucp.redex.dto.Estadisticas.ResumenDTO.EnvioReciente;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.MotivoRechazo;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.VueloRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Cuenta los envíos, vuelos y almacenes para la página de inicio y el panel. */
@Service
@Transactional(readOnly = true)
public class EstadisticasService {
    private static final int MAXIMO_POR_LISTA = 8;
    private static final int ANCHO_TRAMO = 25;
    // Límites para un periodo abierto: caben en cualquier base de datos, a diferencia de LocalDate.MIN y MAX
    private static final LocalDate SIN_INICIO = LocalDate.of(1970, 1, 2);
    private static final LocalDate SIN_FIN = LocalDate.of(9998, 12, 31);

    private final EnvioRepository envioRepository;
    private final VueloRepository vueloRepository;
    private final AeropuertoRepository aeropuertoRepository;

    public EstadisticasService(EnvioRepository envioRepository, VueloRepository vueloRepository,
                               AeropuertoRepository aeropuertoRepository) {
        this.envioRepository = envioRepository;
        this.vueloRepository = vueloRepository;
        this.aeropuertoRepository = aeropuertoRepository;
    }

    public ResumenDTO resumir(LocalDateTime ahora) {
        List<EnvioReciente> ultimos = envioRepository.findTop5ByActivoTrueOrderByIdEnvioDesc().stream()
                .map(envio -> new EnvioReciente(envio.getNumeroTracking(), envio.getAeropuertoOrigen().getNombre(),
                        envio.getAeropuertoDestino().getNombre(), envio.getHoraRealSalidaOrigen(),
                        envio.getNumeroPaquetes(), envio.getEstado()))
                .toList();
        return new ResumenDTO(envioRepository.contarEnCurso(ahora),
                envioRepository.countByEstadoAndActivoTrue("Pendiente"),
                envioRepository.countByEstadoAndActivoTrue("Rechazado"),
                vueloRepository.count(), vueloRepository.primeraSalida(), vueloRepository.ultimaSalida(), ultimos);
    }

    /** Los dos días están incluidos, en GMT. Un día null deja el periodo abierto por ese lado. */
    public EstadisticasDTO calcular(LocalDate desde, LocalDate hasta) {
        LocalDateTime inicio = (desde == null ? SIN_INICIO : desde).atStartOfDay();
        LocalDateTime fin = (hasta == null ? SIN_FIN : hasta).plusDays(1).atStartOfDay();
        List<EnvioResumido> envios = envioRepository.resumirEntre(inicio, fin);
        List<Aeropuerto> aeropuertos = aeropuertoRepository.findAll();

        return new EstadisticasDTO(envios.size(), envios.stream().mapToInt(EnvioResumido::paquetes).sum(),
                contar(envios, "Planificado"), contar(envios, "Pendiente"), contar(envios, "Rechazado"),
                (int) envios.stream().filter(envio -> envio.motivoRechazo() == MotivoRechazo.SIN_VUELOS).count(),
                minutosEntrega(envios), contarPorDia(envios), rutasConMasEnvios(envios, aeropuertos),
                almacenesMasLlenos(aeropuertos, inicio, fin), ocupacionVuelos(vueloRepository.buscarUsadosEntre(inicio, fin)));
    }

    private static int contar(List<EnvioResumido> envios, String estado) {
        return (int) envios.stream().filter(envio -> estado.equals(envio.estado())).count();
    }

    private static Integer minutosEntrega(List<EnvioResumido> envios) {
        var media = envios.stream()
                .filter(envio -> "Planificado".equals(envio.estado()) && envio.llegada() != null)
                .mapToLong(envio -> Duration.between(envio.salida(), envio.llegada()).toMinutes())
                .average();
        return media.isPresent() ? (int) Math.round(media.getAsDouble()) : null;
    }

    /** Incluye los días sin envíos que quedan en medio, para que el eje de fechas no tenga saltos. */
    private static List<Dia> contarPorDia(List<EnvioResumido> envios) {
        TreeMap<LocalDate, List<EnvioResumido>> porDia = envios.stream()
                .collect(Collectors.groupingBy(envio -> envio.salida().toLocalDate(), TreeMap::new, Collectors.toList()));
        if (porDia.isEmpty()) {
            return List.of();
        }
        return porDia.firstKey().datesUntil(porDia.lastKey().plusDays(1))
                .map(fecha -> {
                    List<EnvioResumido> delDia = porDia.getOrDefault(fecha, List.of());
                    return new Dia(fecha, contar(delDia, "Planificado"), contar(delDia, "Pendiente"), contar(delDia, "Rechazado"));
                })
                .toList();
    }

    private static List<Ruta> rutasConMasEnvios(List<EnvioResumido> envios, List<Aeropuerto> aeropuertos) {
        Map<Integer, String> nombres = aeropuertos.stream()
                .collect(Collectors.toMap(Aeropuerto::getIdAeropuerto, Aeropuerto::getNombre));
        return envios.stream()
                .collect(Collectors.groupingBy(envio -> List.of(envio.origen(), envio.destino())))
                .entrySet().stream()
                .map(ruta -> new Ruta(nombres.get(ruta.getKey().get(0)), nombres.get(ruta.getKey().get(1)),
                        ruta.getValue().size(), ruta.getValue().stream().mapToInt(EnvioResumido::paquetes).sum()))
                .sorted(Comparator.comparingInt(Ruta::envios).reversed()
                        .thenComparing(Ruta::origen).thenComparing(Ruta::destino))
                .limit(MAXIMO_POR_LISTA)
                .toList();
    }

    private static List<Almacen> almacenesMasLlenos(List<Aeropuerto> aeropuertos, LocalDateTime inicio, LocalDateTime fin) {
        List<Almacen> almacenes = new ArrayList<>();
        for (Aeropuerto aeropuerto : aeropuertos) {
            aeropuerto.getAlmacenamientoPorIntervalo().entrySet().stream()
                    .filter(hora -> !hora.getKey().isBefore(inicio) && hora.getKey().isBefore(fin) && hora.getValue() > 0)
                    // Si hay empate, la primera hora en la que se llegó al máximo
                    .max(Map.Entry.<LocalDateTime, Integer>comparingByValue()
                            .thenComparing(Map.Entry.<LocalDateTime, Integer>comparingByKey().reversed()))
                    .ifPresent(hora -> almacenes.add(new Almacen(aeropuerto.getNombre(), hora.getValue(),
                            aeropuerto.getCapacidadTotalAlmacen(), hora.getKey())));
        }
        almacenes.sort(Comparator.comparingDouble((Almacen almacen) -> (double) almacen.paquetes() / almacen.capacidad())
                .reversed().thenComparing(Almacen::nombre));
        return almacenes.stream().limit(MAXIMO_POR_LISTA).toList();
    }

    private static List<Ocupacion> ocupacionVuelos(List<Vuelo> vuelos) {
        int[] cantidad = new int[100 / ANCHO_TRAMO];
        for (Vuelo vuelo : vuelos) {
            int usados = vuelo.getCapacidadTotal() - vuelo.getCapacidadDisponible();
            // El techo deja el 25 % justo en el tramo de 1 a 25 %
            int tramo = (int) Math.ceil(100.0 * usados / vuelo.getCapacidadTotal() / ANCHO_TRAMO) - 1;
            cantidad[tramo]++;
        }
        List<Ocupacion> tramos = new ArrayList<>();
        for (int i = 0; i < cantidad.length; i++) {
            tramos.add(new Ocupacion(i * ANCHO_TRAMO, (i + 1) * ANCHO_TRAMO, cantidad[i]));
        }
        return tramos;
    }
}
