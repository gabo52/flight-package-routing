package pe.edu.pucp.redex.dao;

import pe.edu.pucp.redex.model.Envio;

import java.util.ArrayList;

public interface EnvioDAO {

    int insertarEnvio(Envio envio);
    ArrayList<Envio> listarEnviosRegistrados();
}

