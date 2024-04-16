package pe.edu.pucp.redex.dao;

import org.springframework.stereotype.Repository;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.SolicitudEnvio;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Repository("solicitudEnvioDAO")
public class SolicitudEnvioDataAccessService implements SolicitudEnvioDAO{

    private static final ArrayList<SolicitudEnvio> DB = new ArrayList<>();

    /*@Override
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
    }*/

    @Override
    public List<Envio> insertarSolicitudEnvio() {
        List<Envio> envios = new ArrayList<>();
        try {

            //Datos para poder leer el archivo
            File file = new File("C:/vuelos/pack_enviado_EBCI.txt");
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String linea;
            while ((linea = br.readLine()) != null) {
                //Se obtienen los datos individuales por cada línea del archivo
                Envio envio = sacaPalabras(linea);
                envios.add(envio);
            }
            br.close();
            fr.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return envios;
    }

    @Override
    public ArrayList<SolicitudEnvio> listarSolicitudEnvioTodas() {
        return DB;
    }

    public static Envio sacaPalabras(String linea){
        Envio envio = new Envio();
        String[] partes = linea.split(",");

        Aeropuerto origen = new Aeropuerto();
        origen.setCodigo(partes[0].substring(0,4));

        Aeropuerto llegada = new Aeropuerto();
        llegada.setCodigo(partes[0].substring(0,4));

        //Asignación de valores
        envio.setAeropuertoOrigen(origen);
        envio.setIdEnvio(Integer.parseInt(partes[0].substring(4)));
        envio.setAeropuertoDestino(llegada);
        envio.setNumeroPaquetes(Integer.parseInt(partes[2].substring(partes[2].indexOf(":") + 1)));

        return envio;
    }
}
