package pe.edu.pucp.redex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO.Lugar;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO.Ruta;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO.Tramo;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.PaqueteRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Busca un envío por su número de rastreo y dice dónde está en un momento dado. */
@Service
public class RastreoService {
    private final EnvioRepository envioRepository;
    private final PaqueteRepository paqueteRepository;
    private final AeropuertoRepository aeropuertoRepository;

    public RastreoService(EnvioRepository envioRepository, PaqueteRepository paqueteRepository,
                          AeropuertoRepository aeropuertoRepository) {
        this.envioRepository = envioRepository;
        this.paqueteRepository = paqueteRepository;
        this.aeropuertoRepository = aeropuertoRepository;
    }

    @Transactional(readOnly = true)
    public Optional<RastreoDTO> buscar(String numeroTracking, LocalDateTime ahora) {
        return envioRepository.findFirstByNumeroTrackingAndActivoTrue(numeroTracking.trim())
                .map(envio -> describir(envio, ahora));
    }

    private RastreoDTO describir(Envio envio, LocalDateTime ahora) {
        boolean planificado = "Planificado".equals(envio.getEstado());
        List<Ruta> rutas = planificado ? listarRutas(envio, ahora) : List.of();
        return new RastreoDTO(envio.getNumeroTracking(), planificado ? estado(rutas, ahora) : sinRuta(envio),
                envio.getMotivoRechazo(), envio.getNumeroPaquetes(), lugar(envio.getAeropuertoOrigen()), lugar(envio.getAeropuertoDestino()),
                envio.getHoraRealSalidaOrigen(), planificado ? envio.getHoraRealLlegadaDestino() : null, rutas);
    }

    private static String sinRuta(Envio envio) {
        return "Rechazado".equals(envio.getEstado()) ? "Rechazado" : "Pendiente";
    }

    private List<Ruta> listarRutas(Envio envio, LocalDateTime ahora) {
        Map<List<Integer>, List<Vuelo>> vuelosPorRuta = new LinkedHashMap<>();
        Map<List<Integer>, Integer> paquetesPorRuta = new LinkedHashMap<>();
        for (Paquete paquete : paqueteRepository.listarConVuelos(envio.getIdEnvio())) {
            List<Vuelo> vuelos = new ArrayList<>(paquete.getVuelos());
            vuelos.sort(Comparator.comparing(Vuelo::getHoraSalida));
            List<Integer> ids = vuelos.stream().map(Vuelo::getIdVuelo).toList();
            vuelosPorRuta.put(ids, vuelos);
            paquetesPorRuta.merge(ids, 1, Integer::sum);
        }

        Map<Integer, Lugar> lugares = aeropuertoRepository.findAll().stream()
                .collect(Collectors.toMap(Aeropuerto::getIdAeropuerto, RastreoService::lugar));
        List<Ruta> rutas = new ArrayList<>();
        vuelosPorRuta.forEach((ids, vuelos) -> {
            List<Tramo> tramos = vuelos.stream()
                    .map(vuelo -> new Tramo(lugares.get(vuelo.getOrigen()), lugares.get(vuelo.getDestino()),
                            vuelo.getHoraSalida(), vuelo.getHoraLlegada()))
                    .toList();
            rutas.add(new Ruta(paquetesPorRuta.get(ids), ubicacion(tramos, ahora), tramos));
        });
        return rutas;
    }

    private static String ubicacion(List<Tramo> tramos, LocalDateTime ahora) {
        String lugar = null;
        for (Tramo tramo : tramos) {
            if (ahora.isBefore(tramo.salida())) {
                return lugar == null ? "En " + tramo.origen().nombre() + ", esperando su vuelo" : "En escala en " + lugar;
            }
            if (ahora.isBefore(tramo.llegada())) {
                return "Volando de " + tramo.origen().nombre() + " a " + tramo.destino().nombre();
            }
            lugar = tramo.destino().nombre();
        }
        return "Llegó a " + lugar;
    }

    private static String estado(List<Ruta> rutas, LocalDateTime ahora) {
        List<Tramo> tramos = rutas.stream().flatMap(ruta -> ruta.vuelos().stream()).toList();
        if (tramos.stream().allMatch(tramo -> ahora.isBefore(tramo.salida()))) {
            return "En origen";
        }
        return tramos.stream().allMatch(tramo -> !ahora.isBefore(tramo.llegada())) ? "En destino" : "En camino";
    }

    private static Lugar lugar(Aeropuerto aeropuerto) {
        return new Lugar(aeropuerto.getCodigo(), aeropuerto.getNombre());
    }
}
