package pe.edu.pucp.redex.service;

import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.List;

public interface VueloService {
    public List<Vuelo> listarVuelosEntreFechas(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada);

    public List<Vuelo> listarVuelosEntreFechas2(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada);

    public Vuelo insertar(Vuelo vuelo);

    public List<Vuelo> listarVuelosTodos();
}
