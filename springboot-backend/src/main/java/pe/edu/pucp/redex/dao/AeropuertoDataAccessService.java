package pe.edu.pucp.redex.dao;

import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository("aeropuertoDAO")
public class AeropuertoDataAccessService implements AeropuertoDAO {
    private static final ArrayList<Aeropuerto> DB = new ArrayList<>();

    @Override
    public int insertarAeropuerto(Aeropuerto aeropuerto) {
        System.out.println("Data access recibe post");
        DB.add(aeropuerto);
        return 1;
    }

    @Override
    public ArrayList<Aeropuerto> listarAeropuertosTodos() {
        return DB;
    }

    @Override
    public Optional<Aeropuerto> listarPorCodigoCiudad(String codigoCiudad){
        return DB.stream()
                .filter(aeropuerto -> aeropuerto.getCodigo().equals(codigoCiudad)).
                findFirst();
    }

    @Override
    public List<Aeropuerto> getVecinos(List<Vuelo> vuelos) {
        List<Aeropuerto> vecinos = new ArrayList<>();
        // Obtener todos los vuelos que salen de este aeropuerto
        for (Vuelo vuelo : vuelos) {
            if (vuelo.getAeropuertoOrigen().equals(this)) {
                vecinos.add(vuelo.getAeropuertoDestino());
            }
        }
        return vecinos;
    }
}
