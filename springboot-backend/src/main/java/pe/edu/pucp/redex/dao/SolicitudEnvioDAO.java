package pe.edu.pucp.redex.dao;

import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.util.ArrayList;
import java.util.List;

public interface SolicitudEnvioDAO {
    //int insertarSolicitudEnvio(ArrayList<SolicitudEnvio> solicitudEnvio);
    List<Envio> insertarSolicitudEnvio();

    ArrayList<SolicitudEnvio> listarSolicitudEnvioTodas();

}
