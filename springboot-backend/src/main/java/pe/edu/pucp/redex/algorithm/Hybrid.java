package pe.edu.pucp.redex.algorithm;

import pe.edu.pucp.redex.algorithm.model.Cromosoma;
import pe.edu.pucp.redex.dao.SolicitudEnvioDAO;
import pe.edu.pucp.redex.model.SolicitudEnvio;
import pe.edu.pucp.redex.model.SubRuta;
import pe.edu.pucp.redex.model.Vuelo;

import java.util.ArrayList;

public class Hybrid {
    public static SubRuta planificarEnvio(ArrayList<Vuelo> vuelos, String codigoOrigen, String codigoDestino, int cantidadPaquetes){

        ArrayList<Cromosoma> cromosomas = new ArrayList<>();

        // Inicializar aleatoriamente los cromosomas

        //Entramos a un for
            // Calcular su fitness y ordenarlos por fitness
            // Eliminamos a la mitad por fitness
            // Realizamos el cruzamiento

            //Mutamos

            //Creamos grupos dinamicos segun la restriccion de carga

            // Evaluamos diversidad

            // Enviamos cada subgrupo al algoritmo de hormigas
            // Entramos a un for por cada hormiga
                //Escogemos una villa
                // Para cada villa no visitada
                    //Escogemos villa restante
                // Colocamos feromona
                //Evaporamos las pistas segun la ecuacion



        return null;
    }
}
