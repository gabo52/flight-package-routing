package pe.edu.pucp.redex.dao;

import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Envio;

@Repository("envioDAO")
public class EnvioDataAccessService implements EnvioDAO{

    @Override
    public int insertarEnvio(Envio envio) {
        System.out.println("Data access recibe post");
        return 1;
    }
}
