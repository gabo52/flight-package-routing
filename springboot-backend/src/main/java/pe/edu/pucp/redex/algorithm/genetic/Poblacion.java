package pe.edu.pucp.redex.algorithm.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Poblacion {
    private ArrayList<Cromosoma> poblacion;
    private int initialSize;


    public Poblacion(ArrayList<Gen> points,
                     int initialSize) {
        this.poblacion = init(points, initialSize);
        this.initialSize = initialSize;
    }

    Cromosoma getAlpha(){
        return this.poblacion.get(0);
    }

    ArrayList<Cromosoma> init (ArrayList<Gen> points, int initialSize){
        ArrayList<Cromosoma> primeraPoblacion = new ArrayList<>();
        /*
        for(int i=0; i<initialSize;i++){
            // Adaptarlo para nuestro caso
            Cromosoma cromosoma = Cromosoma.crear("SKBO", "SEQM");
            primeraPoblacion.add(cromosoma);
        }
         */

        //Se cargan los aeropuertos y las rutas totales
        LectorArchivos lectorArchivos = new LectorArchivos();
        ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        ArrayList<Vuelo> vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);

        //Se busca a que aeropuerto hace referencia cada codigo (CORI, CDES)
        Aeropuerto origen = null;
        Aeropuerto destino = null;
        for (Aeropuerto aeropuerto : aeropuertos) {
            if (origen == null && aeropuerto.getCodigo().equals("EBCI")) {
                origen = aeropuerto;
            }
            else if (destino == null && aeropuerto.getCodigo().equals("EVRA")) {
                destino = aeropuerto;
            }
            if(origen!= null && destino !=null)break; //Encontró ambos valores
        }

        //Todas las combinaciones se crean con una sola función
        crearRutasRecursivo(new Cromosoma(new ArrayList<>(Arrays.asList(new Gen(origen)))), destino, primeraPoblacion,10, vuelos);

        return primeraPoblacion;
    }

    private void crearRutasRecursivo(Cromosoma rutaActual, Aeropuerto destino, List<Cromosoma> rutas, int escalas, ArrayList<Vuelo>vuelos){

        //Se obtiene el ultimo aeropuerto hasta el momento
        Aeropuerto ultimoAeropuerto = rutaActual.obtenerUltimoAeropuerto(rutaActual);

        //También se detiene cuando la ruta ya superó las 10 escalas
        if(rutaActual.getCromosoma().size()>=escalas)return;

        ///Si el aeropuerto de origen es el mismo que el final se detiene la iteración
        if (ultimoAeropuerto.equals(destino)) {
            rutas.add(rutaActual);
            return;
        }

        //En caso contrario, se itera sobre todas las rutas posibles del origen
        List<Vuelo> vuelosDisponibles = obtenerVuelosDisponibles(ultimoAeropuerto, vuelos);

        for (Vuelo vuelo : vuelosDisponibles) {
            if (!rutaActual.contieneAeropuerto(vuelo.getAeropuertoDestino())) {
                Cromosoma nuevaRuta = new Cromosoma(new ArrayList<>(rutaActual.getCromosoma()));
                nuevaRuta.agregarAeropuerto(vuelo.getAeropuertoDestino());
                crearRutasRecursivo(nuevaRuta, destino, rutas, escalas, vuelos);
            }
        }
    }

    private List<Vuelo> obtenerVuelosDisponibles(Aeropuerto aeropuerto, ArrayList<Vuelo>vuelos) {
        List<Vuelo> vuelosDisponibles = new ArrayList<>();
        for (Vuelo vuelo : vuelos) {
            if (vuelo.getAeropuertoOrigen().equals(aeropuerto)) {
                vuelosDisponibles.add(vuelo);
            }
        }
        return vuelosDisponibles;
    }

    public void update(){
        doCrossOver();
        //TODO
        doMutation();
        doSpawn();
        doSelection();
    }


    void doSelection(){
        this.poblacion.sort(Comparator.comparingDouble(Cromosoma::calcularDistancia));
        this.poblacion = (ArrayList<Cromosoma>) this.poblacion.stream().limit(this.initialSize).collect(Collectors.toList());
    }


    // TODO
    // escoger un nuevo vuelo, la idea es que los vuelos esten concatenados y sean consecutivos
    void doSpawn(){
        IntStream.range(0,1000).forEach(e -> this.poblacion.add(Cromosoma.crear("SKBO", "SEQM")));
    }

    void doMutation(){
        ArrayList<Cromosoma> nuevaPoblacion = new ArrayList<>();
        for(int i=0; i<this.poblacion.size()/10;i++){
            Cromosoma mutacion = this.poblacion.get(
                    Utils.randomIndex(this.poblacion.size())
            ).mutar();
            nuevaPoblacion.add(mutacion);
        }
        this.poblacion.addAll(nuevaPoblacion);
    }

    private void doCrossOver(){
        ArrayList<Cromosoma> nuevaPoblacion = new ArrayList<Cromosoma>();
        for(Cromosoma cromosoma: this.poblacion){
            Cromosoma compa = getCrossOverPartner(cromosoma);
            nuevaPoblacion.addAll(cromosoma.crossOver(compa));
        }
        this.poblacion.addAll(nuevaPoblacion);
    }

    private Cromosoma getCrossOverPartner(Cromosoma cromosoma) {
        Cromosoma partner = this.poblacion.get(Utils.randomIndex(this.poblacion.size()));
        while(cromosoma == partner){
            partner = this.poblacion.get(Utils.randomIndex(this.poblacion.size()));
        }
        return partner;
    }

}
