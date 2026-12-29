package pe.edu.pucp.redex.algorithm;

import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;
import pe.edu.pucp.redex.model.Paquete;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Planifica envíos con el algoritmo de búsqueda que reciba y reserva su espacio en vuelos y almacenes. */
public class Planificador {
    private final BuscadorRutas buscador;

    public Planificador(BuscadorRutas buscador) {
        this.buscador = buscador;
    }

    public BuscadorRutas getBuscador() {
        return buscador;
    }

    public Envio procesarEnvio(Envio envio, SistemaVuelos sistemaVuelos) {
        List<Vuelo> vuelos = reservarRuta(envio, envio.getNumeroPaquetes(), sistemaVuelos);
        if (vuelos == null) {
            procesarPaquetesPorSeparado(envio, sistemaVuelos);
            return envio;
        }

        envio.setVuelos(vuelos);
        envio.setEstado("Planificado");
        LocalDateTime llegada = envio.actualizarHoraRealLlegadaUltimoVuelo();
        for (Paquete paquete : envio.getPaquetes()) {
            paquete.setEstado("Planificado");
            paquete.setVuelos(vuelos);
            paquete.setHoraRealLlegadaDestino(llegada);
        }
        return envio;
    }

    private void procesarPaquetesPorSeparado(Envio envio, SistemaVuelos sistemaVuelos) {
        for (Paquete paquete : envio.getPaquetes()) {
            List<Vuelo> vuelos = reservarRuta(envio, 1, sistemaVuelos);
            if (vuelos == null) {
                rechazar(envio, sistemaVuelos);
                return;
            }
            paquete.setVuelos(vuelos);
            paquete.setHoraRealLlegadaDestino(vuelos.get(vuelos.size() - 1).getHoraLlegada());
            paquete.setEstado("Planificado");
        }

        // El envío reúne los vuelos de todos sus paquetes y llega cuando llega el último
        envio.setVuelos(envio.getPaquetes().stream()
                .flatMap(paquete -> paquete.getVuelos().stream())
                .distinct()
                .sorted(Comparator.comparing(Vuelo::getHoraLlegada))
                .collect(Collectors.toCollection(ArrayList::new)));
        envio.actualizarHoraRealLlegadaUltimoVuelo();
        envio.setEstado("Planificado");
    }

    // El envío se rechaza completo: los paquetes que sí tenían ruta devuelven su espacio
    private void rechazar(Envio envio, SistemaVuelos sistemaVuelos) {
        for (Paquete paquete : envio.getPaquetes()) {
            if (paquete.getVuelos() != null) {
                sistemaVuelos.liberar(paquete.getVuelos(), 1, envio.getHoraRealSalidaOrigen());
                paquete.setVuelos(null);
            }
            paquete.setHoraRealLlegadaDestino(null);
            paquete.setEstado("Rechazado");
        }
        envio.setHoraRealLlegadaDestino(null);
        envio.setEstado("Rechazado");
        boolean hayVuelos = sistemaVuelos.hayVuelosATiempo(envio.getAeropuertoOrigen().getIdAeropuerto(),
                envio.getAeropuertoDestino().getIdAeropuerto(), envio.getHoraRealSalidaOrigen(), envio.getHoraMaximaLlegada());
        envio.setMotivoRechazo(hayVuelos ? MotivoRechazo.SIN_ESPACIO : MotivoRechazo.SIN_VUELOS);
    }

    private List<Vuelo> reservarRuta(Envio envio, int cantPaquetes, SistemaVuelos sistemaVuelos) {
        return reservarRuta(envio.getAeropuertoOrigen().getIdAeropuerto(), envio.getAeropuertoDestino().getIdAeropuerto(),
                cantPaquetes, envio.getHoraRealSalidaOrigen(), envio.getHoraMaximaLlegada(), sistemaVuelos);
    }

    /** Busca una ruta y reserva su espacio. Devuelve null, sin reservar nada, si no la hay. */
    public List<Vuelo> reservarRuta(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                                    LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        List<Vuelo> ruta = buscador.buscarRuta(origen, destino, cantPaquetes, horaDespacho, horaLimiteLlegada, sistemaVuelos);
        if (ruta != null) {
            sistemaVuelos.reservar(ruta, cantPaquetes, horaDespacho);
        }
        return ruta;
    }
}
