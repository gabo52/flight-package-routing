package pe.edu.pucp.redex.dao;

import pe.edu.pucp.redex.model.Aeropuerto;

import java.util.ArrayList;
import java.util.Optional;

public interface AeropuertoDAO {
    int insertarAeropuerto(Aeropuerto aeropuerto);

    ArrayList<Aeropuerto> listarAeropuertosTodos();

    Optional<Aeropuerto> listarPorCodigoCiudad(String codigoCiudad);
}