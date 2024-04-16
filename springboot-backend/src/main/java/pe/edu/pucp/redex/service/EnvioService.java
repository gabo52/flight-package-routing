package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dao.EnvioDAO;
import pe.edu.pucp.redex.model.Envio;

import java.util.ArrayList;

@Service
public class EnvioService {
    private final EnvioDAO envioDAO;

    @Autowired
    public EnvioService(@Qualifier("envioDAO") EnvioDAO envioDAO) {
        this.envioDAO = envioDAO;
    }

    public int insertarEnvio(Envio envio){
        System.out.println("Service recibe post");
        return envioDAO.insertarEnvio(envio);
    }

    public ArrayList<Envio> listarEnviosRegistrados(){
        return envioDAO.listarEnviosRegistrados();
    }



}
