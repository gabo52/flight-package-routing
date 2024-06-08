package pe.edu.pucp.redex.service;

import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.VueloDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VueloService {
    public List<Vuelo> listarVuelosEntreFechas(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada);

    public List<Vuelo> listarVuelosEntreFechas2(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada);

    public Vuelo insertar(Vuelo vuelo);

    public List<Vuelo> listarVuelosTodos();

    public Optional<Vuelo> listarXId(int id);

    public List<VueloDTO> listarVuelosDTO();

    public void eliminarTodosBD();
}
