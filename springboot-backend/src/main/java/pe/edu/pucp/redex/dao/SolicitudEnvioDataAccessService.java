package pe.edu.pucp.redex.dao;

import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.algorithm.Hybrid;
import pe.edu.pucp.redex.model.SolicitudEnvio;
import pe.edu.pucp.redex.service.SolicitudEnvioService;

import java.util.ArrayList;
import java.util.List;

@Repository("solicitudEnvioDAO")
public class SolicitudEnvioDataAccessService implements SolicitudEnvioDAO{

    private static final ArrayList<SolicitudEnvio> DB = new ArrayList<>();

    @Override
    public int insertarSolicitudEnvio(ArrayList<SolicitudEnvio> solicitudesEnvio) {
        for(SolicitudEnvio solicitud: solicitudesEnvio){
            SolicitudEnvio _solicitudEnvio = new SolicitudEnvio(
                    solicitud.getCiudadOrigen(),
                    solicitud.getFechaOrigen(),
                    solicitud.getHoraOrigen(),
                    solicitud.getCiudadDestino(),
                    solicitud.getCantidadPaquetes()
            );
            DB.add(_solicitudEnvio);
        }
        return 1;
    }

    @Override
    public ArrayList<SolicitudEnvio> listarSolicitudEnvioTodas() {
        return DB;
    }

}
