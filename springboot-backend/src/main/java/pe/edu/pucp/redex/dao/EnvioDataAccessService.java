package pe.edu.pucp.redex.dao;

import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.util.ArrayList;
import java.util.List;

@Repository("envioDAO")
public class EnvioDataAccessService implements EnvioDAO{
    private static final ArrayList<Envio> DB = new ArrayList<>();

    @Override
    public int insertarEnvio(Envio envio) {
        System.out.println("Data access recibe post");
        return 1;
    }

    @Override
    public ArrayList<Envio> listarEnviosRegistrados() {
        return DB;
    }
}
