package pe.edu.pucp.redex.dao;

import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.util.ArrayList;
import java.util.List;

@Repository("solicitudEnvioDAO")
public class SolicitudEnvioDataAccessService implements SolicitudEnvioDAO{

    private static final List<SolicitudEnvio> DB = new ArrayList<>();
    @Override
    public int insertarSolicitudEnvio(SolicitudEnvio solicitudEnvio) {
        SolicitudEnvio _solicitudEnvio = new SolicitudEnvio(
                solicitudEnvio.getCiudadOrigen(),
                solicitudEnvio.getFechaOrigen(),
                solicitudEnvio.getHoraOrigen(),
                solicitudEnvio.getCiudadDestino(),
                solicitudEnvio.getCantidadPaquetes()
        );

        DB.add(_solicitudEnvio);
        System.out.println("Data access recibe post");
        return 1;
    }

    @Override
    public List<SolicitudEnvio> listarSolicitudEnvioTodas() {
        return DB;
    }
}
