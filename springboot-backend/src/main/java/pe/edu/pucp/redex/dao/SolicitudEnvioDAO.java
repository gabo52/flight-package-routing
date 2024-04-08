package pe.edu.pucp.redex.dao;

import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.util.List;

public interface SolicitudEnvioDAO {
    int insertarSolicitudEnvio(SolicitudEnvio solicitudEnvio);
    List<SolicitudEnvio> listarSolicitudEnvioTodas();
}
