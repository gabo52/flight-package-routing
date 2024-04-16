package pe.edu.pucp.redex.dao;

import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.util.ArrayList;
import java.util.List;

public interface SolicitudEnvioDAO {
    int insertarSolicitudEnvio(ArrayList<SolicitudEnvio> solicitudEnvio);
    ArrayList<SolicitudEnvio> listarSolicitudEnvioTodas();

}
