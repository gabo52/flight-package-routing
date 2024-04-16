package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dao.SolicitudEnvioDAO;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.util.ArrayList;
import java.util.List;

@Service
public class SolicitudEnvioService {
    private final SolicitudEnvioDAO solicitudEnvioDAO;

    @Autowired
    public SolicitudEnvioService(@Qualifier("solicitudEnvioDAO") SolicitudEnvioDAO solicitudEnvioDAO) {
        this.solicitudEnvioDAO = solicitudEnvioDAO;
    }

    /*
    public int insertarSolicitudEnvioDAO(ArrayList<SolicitudEnvio> solicitudEnvio){
        System.out.println("Service recibe post");
        return solicitudEnvioDAO.insertarSolicitudEnvio(solicitudEnvio);
    }
*/
    public List<Envio> insertarSolicitudEnvioDAO(){
        System.out.println("Service recibe post");
        return solicitudEnvioDAO.insertarSolicitudEnvio();
    }

    public ArrayList<SolicitudEnvio> listarSolicitudesTodas(){
        return solicitudEnvioDAO.listarSolicitudEnvioTodas();
    }

}
