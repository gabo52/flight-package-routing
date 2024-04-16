package pe.edu.pucp.redex.algorithm;
import pe.edu.pucp.redex.model.Cromosoma;
import pe.edu.pucp.redex.model.SubRuta;
import pe.edu.pucp.redex.model.Vuelo;
import java.util.ArrayList;
import java.util.Random;

public class HybridAlgorithm {
    private static final int ITERACIONES = 50;
    private static final int TAM_POBLACION = 100;
    public static SubRuta planificarEnvio(ArrayList<Vuelo> vuelos, String codigoOrigen, String codigoDestino, int cantidadPaquetes){

        ArrayList<Cromosoma> cromosomas = new ArrayList<>();

        inicializarCromosomas(cromosomas,TAM_POBLACION,vuelos,codigoOrigen,cantidadPaquetes);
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

    public static void inicializarCromosomas(
            ArrayList<Cromosoma> cromosomas,
            int tamPoblacion,
            ArrayList<Vuelo> vuelos,
            String codigoOrigen,
            int cantidadPaquetes){

        ArrayList<Vuelo> _vuelosSeleccionados = new ArrayList<>();
        filtrarVuelos(_vuelosSeleccionados,vuelos,codigoOrigen);
        for(int i=0; i<tamPoblacion;i++){
            Cromosoma _cromosoma = new Cromosoma();

            Random rand = new Random();
            int index = rand.nextInt(vuelos.size());

            Vuelo _vuelo = _vuelosSeleccionados.get(index);
            //Aeropuerto _origen = new Aeropuerto();

            SubRuta _subRuta = new SubRuta();
            //Agregamos a la subruta

        }

    }

    public static ArrayList<Vuelo> filtrarVuelos(
            ArrayList<Vuelo> vuelosSeleccionados,
            ArrayList<Vuelo> vuelos,
            String codigoOrigen){
        return vuelosSeleccionados;
    }
}
