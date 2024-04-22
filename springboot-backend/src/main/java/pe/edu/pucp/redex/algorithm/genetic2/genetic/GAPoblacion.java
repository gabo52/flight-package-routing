package pe.edu.pucp.redex.algorithm.genetic2.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Cromosoma;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class GAPoblacion {
    ArrayList<Aeropuerto> aeropuertos;
    ArrayList<Vuelo> vuelos;
    private ArrayList<ArrayList<GACromosoma>> poblacion;
    private int initialSize;

    private int maxNumEscalas;


    public GAPoblacion(int tamPoblacion, int numEscalas) {
        this.initialSize = tamPoblacion;
        this.maxNumEscalas = numEscalas;
        this.poblacion = init(tamPoblacion,numEscalas);

    }


    ArrayList<ArrayList<GACromosoma>> init (int tamPoblacion, int numEscalas){
        ArrayList<ArrayList<GACromosoma>> primeraPoblacion = new ArrayList<>(5);
        int rutasPorEscala = tamPoblacion/numEscalas;
        this.aeropuertos = LectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        this.vuelos = LectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);

        //Se busca a que aeropuerto hace referencia cada codigo (CORI, CDES)
        Aeropuerto origen = null;
        Aeropuerto destino = null;
        for (Aeropuerto aeropuerto : aeropuertos) {
            if (origen == null && aeropuerto.getCodigo().equals("SKBO")) {
                origen = aeropuerto;
            }
            else if (destino == null && aeropuerto.getCodigo().equals("SEQM")) {
                destino = aeropuerto;
            }
            if(origen!= null && destino !=null)break; //Encontró ambos valores
        }

        System.out.println("Origen-destino: "+origen.getCodigo() + " --> " + destino.getCodigo());
        //Rutas por escala es igual al numero de planes de vuelo existente en un cromosoma con una misma cantidad de escaalas
        for(int i=0;i<numEscalas;i++){
            crearRutas(origen,destino,primeraPoblacion,aeropuertos,vuelos,i,5000);
        }

        return primeraPoblacion;
    }

    private void crearRutas(Aeropuerto origen, Aeropuerto destino,ArrayList<ArrayList<GACromosoma>> primeraPoblacion,
                            ArrayList<Aeropuerto> aeropuertos, ArrayList<Vuelo> vuelos, int escalas, int maxNumRutas){
        //TODO
        //Creamos una ruta para un determinado numero de escalas
        // Revisar logica de carga de recursividad

        //Creamos un gen con longitud de la ruta con sus respectivas escalas
        GAGen genes[] = new GAGen[escalas+2];
        for (int j = 0; j < genes.length; j++) {
            genes[j] = new GAGen(); // O cualquier otra forma de inicialización que necesites
        }
        genes[0] = new GAGen(origen);

        GACromosoma nuevoCromosoma = new GACromosoma(genes);
        //crearCromosomaSolucion(nuevoCromosoma,escalas);
        //primeraPoblacion.add(nuevoCromosoma);
        ArrayList<GACromosoma> nuevosCromosomas = new ArrayList<>();
        crearRutasRecursivo3(0,nuevoCromosoma,nuevosCromosomas,escalas,destino,maxNumRutas);
        nuevosCromosomas.sort(Comparator.comparingDouble(GACromosoma::getDistance));
        nuevosCromosomas = (ArrayList<GACromosoma>) nuevosCromosomas.stream().limit(maxNumRutas).collect(Collectors.toList());
        primeraPoblacion.add(nuevosCromosomas);
    }

    private void crearRutasRecursivo2(int iterador, GACromosoma rutaActual,ArrayList<GACromosoma> rutas, int escalas,
                                      Aeropuerto destino) {

        //Se obtiene el ultimo aeropuerto en las escalas hasta el momento
        Aeropuerto ultimoAeropuertoRutaActual = rutaActual.obtenerUltimoAeropuertoRutaActual(iterador);


        //Si el aeropuerto de origen es el mismo que el final se detiene la iteración
        //También se detiene cuando la ruta ya superó las 10 escalas
        if (iterador > escalas) {
            if (ultimoAeropuertoRutaActual.getCodigo().equals(destino.getCodigo())) {
                GACromosoma copia = new GACromosoma(rutaActual);
                rutas.add(copia);
            } else if (rutaActual.esVueloDirecto()) {
                if (existeVueloDirecto(ultimoAeropuertoRutaActual, destino)) {
                    rutas.add(rutaActual);
                }
            }
            return;
        }
        // Escalas = 1
        //   0         1        2       3
        // SKBO  -->  LIM  --> BRA --> BAR


        //En caso contrario, se itera sobre todas las rutas posibles del origen
        List<Vuelo> vuelosDisponibles = obtenerVuelosDisponibles(ultimoAeropuertoRutaActual, vuelos);

        for (Vuelo vuelo : vuelosDisponibles) {
            if (!rutaActual.contieneAeropuerto(vuelo.getAeropuertoDestino())) {
                GAGen[] nuevosGenes;
                nuevosGenes = rutaActual.getGenes();
                GACromosoma nuevaRuta = new GACromosoma(nuevosGenes);
                nuevosGenes = nuevaRuta.getGenes();
                GAGen genEscogido = nuevosGenes[iterador + 1];
                genEscogido.setAeropuerto(vuelo.getAeropuertoDestino());
                crearRutasRecursivo2(iterador + 1, nuevaRuta, rutas, escalas, destino);
            }
        }
    }

    private void crearRutasRecursivo3(int iterador, GACromosoma rutaActual,ArrayList<GACromosoma> rutas, int escalas,
                                      Aeropuerto destino,int maxNumRutas) {


        if(rutas.size()>maxNumRutas)return;

        //Se obtiene el ultimo aeropuerto en las escalas hasta el momento
        Aeropuerto ultimoAeropuertoRutaActual = rutaActual.obtenerUltimoAeropuertoRutaActual(iterador);


        //Si el aeropuerto de origen es el mismo que el final se detiene la iteración
        //También se detiene cuando la ruta ya superó las 10 escalas

        if (iterador > escalas) {
            if (ultimoAeropuertoRutaActual.getCodigo().equals(destino.getCodigo())) {
                GACromosoma copia = new GACromosoma(rutaActual);
                rutas.add(copia);
            }
            return;
        }

        // Si no esta en el numero de escalas y ya llego al destino, se borra
        // TODO

        if (ultimoAeropuertoRutaActual.getCodigo().equals(destino.getCodigo())) {
            return;
        }
        // Escalas = 1
        //   0         1        2       3
        // SKBO  -->  LIM  --> BRA --> BAR

        //En caso contrario, se itera sobre todas las rutas posibles del origen
        List<Vuelo> vuelosDisponibles = obtenerVuelosDisponibles(ultimoAeropuertoRutaActual, vuelos);


        for (Vuelo vuelo : vuelosDisponibles) {
            if (!rutaActual.contieneAeropuerto(vuelo.getAeropuertoDestino())) {
                GAGen[] nuevosGenes;
                nuevosGenes = rutaActual.getGenes();
                GAGen genEscogido = nuevosGenes[iterador + 1];
                genEscogido.setAeropuerto(vuelo.getAeropuertoDestino());
                crearRutasRecursivo3(iterador + 1, rutaActual, rutas, escalas, destino,maxNumRutas);

                nuevosGenes[iterador+1].setAeropuerto(null);
            }
        }
    }

    //Revisar logica
    private void crearRutasRecursivo(int iteracion , GACromosoma rutaActual){
        //Variable auxiliar para los genes del cromosoma
        GAGen[] rutas = rutaActual.getGenes();
        if(iteracion == rutas.length -1){
            return;
        }

        Aeropuerto ultimoAeropuerto = rutas[iteracion].getAeropuerto();

        for(Vuelo vuelo: this.vuelos){
            if(!rutaActual.contieneAeropuerto(vuelo.getAeropuertoDestino())){
                iteracion++;
                rutas[iteracion].setAeropuerto(vuelo.getAeropuertoDestino());
                crearRutasRecursivo(iteracion,rutaActual);
            }
        }
    }
    private List<Vuelo> obtenerVuelosDisponibles(Aeropuerto aeropuerto, ArrayList<Vuelo>vuelos) {
        List<Vuelo> vuelosDisponibles = new ArrayList<>();
        for (Vuelo vuelo : vuelos) {
            if (vuelo.getAeropuertoOrigen().getCodigo().equals(aeropuerto.getCodigo())) {
                vuelosDisponibles.add(vuelo);
            }
        }
        return vuelosDisponibles;
    }

    public void update(){
        //TODO
        //doCrossOver();
        //doMutation();
        //doSpawn();
        //doSelection();
    }



    // TODO
    // escoger un nuevo vuelo, la idea es que los vuelos esten concatenados y sean consecutivos
    //void doSpawn(){
    //    IntStream.range(0,1000).forEach(e -> this.poblacion.add(GACromosoma.crear("SKBO", "SEQM")));
    //}




    public void imprimirRutas(){
        // Iteramos por escalas
        for(int i=0;i<this.poblacion.size();i++){
            imprimirRutasPorEscala(i);
        }
    }

    //1
    private void imprimirRutasPorEscala(int escala){
        boolean existenVuelos = false;
        ArrayList<GACromosoma> vuelosPorEscala = this.poblacion.get(escala);
        System.out.println("Vuelos con "+ escala + " escalas");
        for(int i=0; i<vuelosPorEscala.size();i++){
            vuelosPorEscala.get(i).imprimirRuta();
            existenVuelos = true;
        }

        if(!existenVuelos){
            System.out.println("No se encontraron vuelos con "+ (escala)+" escalas");
        }

    }

    private boolean existeVueloDirecto(Aeropuerto origen, Aeropuerto destino){
        List<Vuelo> vuelosDisponibles = obtenerVuelosDisponibles(origen, vuelos);
        for(Vuelo vuelo: vuelosDisponibles){
            if(vuelo.getAeropuertoDestino().getCodigo().equals(destino.getCodigo())){
                return true;
            }
        }
        return false;
    }
}
