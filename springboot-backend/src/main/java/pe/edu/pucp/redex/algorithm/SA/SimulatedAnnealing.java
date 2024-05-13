package pe.edu.pucp.redex.algorithm.SA;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class SimulatedAnnealing {
    double temperaturaInicial;
    double temperaturaFinal;
    double factorEnfriamiento;
    int iteracionesPorTemperatura;
    ArrayList<Aeropuerto> aeropuertos;
    ArrayList<Vuelo> vuelos;
    private Map<Aeropuerto, List<Vuelo>> vuelosPorAeropuerto;
    private boolean primeraIteracion;
    private LocalDateTime fechaHoraPrevia;

    private LocalDateTime fechaHoraMax;
    public SimulatedAnnealing(double temperaturaInicial, double temperaturaFinal, double factorEnfriamiento, int iteracionesPorTemperatura) {
        this.temperaturaInicial = temperaturaInicial;
        this.temperaturaFinal = temperaturaFinal;
        this.factorEnfriamiento = factorEnfriamiento;
        this.iteracionesPorTemperatura = iteracionesPorTemperatura;
        LectorArchivos lectorArchivos = new LectorArchivos();
        this.aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        this.vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt",aeropuertos);
        this.vuelosPorAeropuerto = new HashMap<>();
        // Llenar el mapa con los vuelos por aeropuerto
        for (Aeropuerto aeropuerto : aeropuertos) {
            List<Vuelo> vuelosDesdeAeropuerto = obtenerVuelosDesdeAeropuerto(aeropuerto, vuelos);
            vuelosPorAeropuerto.put(aeropuerto, vuelosDesdeAeropuerto);
        }
        this.primeraIteracion = true;
    }

    public Ruta encontrarRuta(Aeropuerto origen, Aeropuerto destino, int horaMaxima) {
        //Definicion de tiempos
        ZoneId gmtMinus5 = ZoneId.ofOffset("GMT", ZoneOffset.ofHours(-5));
        ZonedDateTime nowInGMTMinus5 = ZonedDateTime.now(gmtMinus5);
        fechaHoraPrevia = nowInGMTMinus5.toLocalDateTime();
        int horasMax = calculaHorasMax(origen, destino);
        fechaHoraMax = fechaHoraPrevia.plusHours(horasMax);

        //Creación de la ruta inicial
        Ruta mejorRuta = new Ruta();
        Ruta solucionActual = new Ruta();
        LocalDateTime previa = fechaHoraPrevia;
        solucionActual.setVuelos(crearRutaAleatoria(origen, destino, previa, new ArrayList<>()));
        int temperatura = (int) temperaturaInicial;
        mejorRuta =  solucionActual;
        double energiaMejorRuta = 0;

        while (temperatura > temperaturaFinal) {
            for (int i = 0; i < iteracionesPorTemperatura; i++) {
                //Ruta vecina = generarVecina(solucionActual);
                Ruta vecina = new Ruta();
                vecina.setVuelos(crearRutaAleatoria(origen, destino, previa, new ArrayList<>()));

                // Calcular energía de las soluciones
                double energiaActual = calcularEnergia(solucionActual, horaMaxima);
                double energiaVecina = calcularEnergia(vecina, horaMaxima);

                if (aceptarSolucion(energiaActual, energiaVecina, temperatura)) {
                    solucionActual = vecina;
                    if (energiaVecina <  energiaMejorRuta) {
                        mejorRuta = vecina;
                        energiaMejorRuta = calcularEnergia(mejorRuta, horaMaxima);
                    }
                }
            }
            temperatura *= factorEnfriamiento;
        }

        return mejorRuta;
    }
/*
    private Ruta generarSolucionInicial(Aeropuerto origen, Aeropuerto destino) {
        // Generar una ruta aleatoria desde el origen hasta el destino
        Ruta rutaInicial = new Ruta();
        Aeropuerto ini = origen;
        Aeropuerto fin = destino;
        Vuelo vueloInicial = null;
        Vuelo vueloIntermedio = null;
        while(true){
            vueloInicial = obtenerVueloAleatorio(ini, fin);
            if(vueloInicial!=null){
                rutaInicial.vuelos.add(vueloInicial);

                if(fin.getCodigo().equals(destino.getCodigo()))break;
                else {
                    vueloIntermedio=obtenerVueloAleatorio(fin, destino);
                    if(vueloIntermedio!=null){
                        rutaInicial.vuelos.add(vueloIntermedio);
                        break;
                    }
                    else{
                        Aeropuerto intermedio = obtenerAeropuertoAleatorioExcepto(rutaInicial.getVuelos());
                        ini = fin;
                        fin = intermedio;
                        continue;
                    }
                }
            }
            else{
                Aeropuerto intermedio = obtenerAeropuertoAleatorioExcepto(rutaInicial.getVuelos());
                fin = intermedio;
                continue;
            }
        }


        return rutaInicial;
    }


 */

    private List<Vuelo> crearRutaAleatoria (Aeropuerto origen, Aeropuerto destino, LocalDateTime previa, List<Vuelo> rutaTotal){
        //Encontrar la ruta directa
        Random rand = new Random();
        Ruta rutaInicial = new Ruta();
        List<Vuelo> original = new ArrayList<>();
        Aeropuerto origenRelativo = origen;
        while(true){
            Vuelo vuelo = obtenerVueloAleatorio(origenRelativo, destino, previa);
            //Verificamos que exista el vuelo y la hora de salida sea mayor a la ultima hora de llegada

            if(vuelo!=null ){ //&& vuelo.getHoraSalidaOrigen().getHour() > horaLlegada
                List<Vuelo> newRuta =  null;

                //Seteamos la fecha de cada vuelo
                vuelo.setHoraSalidaOrigen(vuelo.getHoraSalidaOrigen().with(previa.toLocalDate()));
                vuelo.setHoraLlegadaDestino(vuelo.getHoraLlegadaDestino().with(previa.toLocalDate()));

                //Verificamos concordancia
                if(vuelo.getHoraSalidaOrigen().compareTo(previa)<0){
                    //El vuelo es al siguiente día
                    vuelo.setHoraSalidaOrigen(vuelo.getHoraSalidaOrigen().plusDays(1));
                    vuelo.setHoraLlegadaDestino(vuelo.getHoraLlegadaDestino().plusDays(1));
                }
                if(!esMismoDia(vuelo)){
                    vuelo.setHoraLlegadaDestino(vuelo.getHoraLlegadaDestino().plusDays(1));
                }
                original.add(vuelo);
                rutaTotal.add(vuelo);
                rutaInicial.setVuelos(original);


                //Se actualiza la ultima hora previa
                previa = vuelo.getHoraLlegadaDestino();

                //Opcion 0: Devolver ruta
                //Opcion 1: Añadir nodo
                int opcion = rand.nextInt(2);
                if(opcion==1){
                    while(true){
                        //Encontrar aeropuerto aleatorio
                        Aeropuerto intermedio = obtenerAeropuertoAleatorioExcepto(rutaTotal);
                        Vuelo vuelo2 = obtenerVueloAleatorio(origenRelativo, intermedio, previa);
                        if(vuelo2!=null){
                            //Se setean fechas nuevamente
                            vuelo2.setHoraSalidaOrigen(vuelo2.getHoraSalidaOrigen().with(previa.toLocalDate()));
                            vuelo2.setHoraLlegadaDestino(vuelo2.getHoraLlegadaDestino().with(previa.toLocalDate()));

                            //Verificamos concordancia
                            if(vuelo2.getHoraSalidaOrigen().compareTo(previa)<0){
                                //El vuelo es al siguiente día
                                vuelo2.setHoraSalidaOrigen(vuelo2.getHoraSalidaOrigen().plusDays(1));
                                vuelo2.setHoraLlegadaDestino(vuelo2.getHoraLlegadaDestino().plusDays(1));
                            }
                            if(!esMismoDia(vuelo2)){
                                vuelo2.setHoraLlegadaDestino(vuelo2.getHoraLlegadaDestino().plusDays(1));
                            }
                            previa = vuelo2.getHoraLlegadaDestino();
                            //Recursividad para hallar la otra parte de la ruta
                            List<Vuelo> nuevaRuta = crearRutaAleatoria(intermedio, destino, previa, rutaTotal);
                            if(newRuta!=null){
                                nuevaRuta.add(0, vuelo2);
                                return nuevaRuta;
                            }
                            else{
                                //No se pudo añadir un nuevo vuelo
                                return rutaInicial.getVuelos();
                            }
                        }
                        //Si despues de cierto tiempo no encuentra nada, se retorna la ruta actual;
                    }
                }
                else{
                    //Se retorna la ruta tal cual
                    return rutaInicial.getVuelos();
                }
            }
            else{
                //Iteramos hasta encontrar conexión del vuelo principal con algún aeropuerto intermedio
                while(true){
                    Aeropuerto intermedio = obtenerAeropuertoAleatorioExcepto(rutaTotal);
                    Vuelo vuelo3 = obtenerVueloAleatorio(origenRelativo, intermedio, previa);
                    if(vuelo3!=null){
                        //Se setean fechas nuevamente
                        vuelo3.setHoraSalidaOrigen(vuelo3.getHoraSalidaOrigen().with(previa.toLocalDate()));
                        vuelo3.setHoraLlegadaDestino(vuelo3.getHoraLlegadaDestino().with(previa.toLocalDate()));

                        //Verificamos concordancia
                        if(vuelo3.getHoraSalidaOrigen().compareTo(previa)<0){
                            //El vuelo es al siguiente día
                            vuelo3.setHoraSalidaOrigen(vuelo3.getHoraSalidaOrigen().plusDays(1));
                            vuelo3.setHoraLlegadaDestino(vuelo3.getHoraLlegadaDestino().plusDays(1));
                        }
                        if(!esMismoDia(vuelo3)){
                            vuelo3.setHoraLlegadaDestino(vuelo3.getHoraLlegadaDestino().plusDays(1));
                        }

                        original.add(vuelo3);
                        rutaTotal.add(vuelo3);
                        origenRelativo = intermedio;

                        //Se actualiza la ultima hora previa
                        previa = vuelo3.getHoraLlegadaDestino();

                        break;
                    }
                    //Si despues de cierto tiempo no encuentra nada, se devuelve null
                }
            }
        }
    }

    private Vuelo obtenerVueloAleatorio(Aeropuerto origen, Aeropuerto destino, LocalDateTime ultima) {
        Random rand = new Random();
        Vuelo vueloAleatorio = null;

        // Obtener la lista de vuelos desde el aeropuerto de origen
        List<Vuelo> vuelosDesdeOrigen = vuelosPorAeropuerto.get(origen);

        // Si hay vuelos desde el origen, seleccionar uno aleatorio que llegue al destino
        if (vuelosDesdeOrigen != null && !vuelosDesdeOrigen.isEmpty()) {
            List<Vuelo> vuelosAlDestino = vuelosDesdeOrigen.stream()
                    .filter(vuelo -> vuelo.getAeropuertoDestino().equals(destino))
                    .sorted(Comparator.comparing(Vuelo::getHoraSalidaOrigen))
                    .collect(Collectors.toList());

            if (!vuelosAlDestino.isEmpty()) {
                //vueloAleatorio = vuelosAlDestino.get(rand.nextInt(vuelosAlDestino.size()));
                vueloAleatorio = vuelosAlDestino.stream()
                        .filter(vuelo -> vuelo.getHoraSalidaOrigen().toLocalTime().isAfter(ultima.toLocalTime()))
                        .findFirst()
                        .orElseGet(() -> vuelosAlDestino.isEmpty() ? null : vuelosAlDestino.get(0));
            }
        }

        return vueloAleatorio;
    }

    /*
    private Ruta generarVecina(Ruta ruta) {
        // Generar una solución vecina a partir de la ruta actual
        Ruta rutaVecina = new Ruta();
        Random rand = new Random();

        // Copiar los vuelos de la ruta actual
        for (Vuelo vuelo : ruta.vuelos) {
            rutaVecina.vuelos.add(vuelo);
        }

        //Opcion 0: añadir nodo
        //Opcion 1: cambiar nodo
        int opcion = rand.nextInt(2);

        while(true){
            //Obtenemos uno de los vuelos random
            int indiceVueloModificado = rand.nextInt(rutaVecina.vuelos.size());
            Vuelo vueloModificado = rutaVecina.vuelos.get(indiceVueloModificado);
            Aeropuerto nuevoDestino = obtenerAeropuertoAleatorioExcepto(rutaVecina.getVuelos());


            //Solo se puede cambiar una escala cuando la ruta no es directa
            if(opcion == 1 && rutaVecina.getVuelos().size()!=1){
                Vuelo vueloConsecutivo = null;
                if(indiceVueloModificado>0){
                    //Caso para cuando cambia el aeropuerto intermedio entre el nodo elegido y el anterior
                    vueloConsecutivo = rutaVecina.vuelos.get(indiceVueloModificado-1);
                    Vuelo primervuelo = obtenerVueloAleatorio(vueloConsecutivo.getAeropuertoOrigen(), nuevoDestino);
                    if(primervuelo == null)continue; //Si el aeropuerto no puede ser conectado por ambos extremos se elige otro
                    Vuelo segundoVuelo = obtenerVueloAleatorio(nuevoDestino, vueloModificado.getAeropuertoDestino());
                    if(segundoVuelo == null)continue;
                    rutaVecina.vuelos.set(indiceVueloModificado, segundoVuelo);
                    rutaVecina.vuelos.set(indiceVueloModificado-1, primervuelo);
                    break;
                }
                else{
                    //Caso para cambiar el aeropuerto del nodo inicial
                    vueloConsecutivo = rutaVecina.vuelos.get(indiceVueloModificado+1);
                    Vuelo primervuelo = obtenerVueloAleatorio(vueloModificado.getAeropuertoOrigen(), nuevoDestino);
                    if(primervuelo == null)continue;
                    Vuelo segundoVuelo = obtenerVueloAleatorio(nuevoDestino, vueloConsecutivo.getAeropuertoDestino());
                    if(segundoVuelo == null)continue;
                    rutaVecina.vuelos.set(indiceVueloModificado, primervuelo);
                    rutaVecina.vuelos.set(indiceVueloModificado+1, segundoVuelo);
                    break;
                }
            }
            else{
                //Se añade un nuevo vuelo a la ruta
                Aeropuerto origen =  vueloModificado.getAeropuertoOrigen();
                Aeropuerto destino =  vueloModificado.getAeropuertoDestino();

                Vuelo primervuelo = obtenerVueloAleatorio(origen, nuevoDestino);
                if(primervuelo == null)continue;
                Vuelo segundoVuelo = obtenerVueloAleatorio(nuevoDestino, destino);
                if(segundoVuelo == null)continue;
                rutaVecina.vuelos.set(indiceVueloModificado, segundoVuelo);
                rutaVecina.vuelos.add(indiceVueloModificado, primervuelo);
                break;
            }
        }
        return rutaVecina;
    }


     */
    private Aeropuerto obtenerAeropuertoAleatorioExcepto(List<Vuelo> vuelos) {
        Random rand = new Random();
        Aeropuerto aeropuertoAleatorio = null;

        // Obtener una lista de aeropuertos que no sean ni el origen ni el destino
        List<Aeropuerto> aeropuertosExceptoOrigenYDestino = new ArrayList<>(aeropuertos);

        for(Vuelo vuelo : vuelos){
            aeropuertosExceptoOrigenYDestino.remove(vuelo.getAeropuertoOrigen());
            aeropuertosExceptoOrigenYDestino.remove(vuelo.getAeropuertoDestino());
        }

        // Si hay aeropuertos disponibles, seleccionar uno aleatorio de la lista
        if (!aeropuertosExceptoOrigenYDestino.isEmpty()) {
            aeropuertoAleatorio = aeropuertosExceptoOrigenYDestino.get(rand.nextInt(aeropuertosExceptoOrigenYDestino.size()));
        }

        return aeropuertoAleatorio;
    }

    private double calcularEnergia(Ruta ruta, int horaMaxima) {
        // Calcular la "energía" de una solución (puede ser tiempo total de vuelo, número de escalas, etc.)
        double tiempoTotal = 0;
        LocalDateTime horaLlegada = null;

        for (Vuelo vuelo : ruta.getVuelos()) {
            // Calcula la diferencia de horas entre la salida y la llegada de cada vuelo
            //long horasVuelo = vuelo.getHoraSalidaOrigen().until(vuelo.getHoraLlegadaDestino(), ChronoUnit.HOURS);
            Aeropuerto origen = vuelo.getAeropuertoOrigen();
            Aeropuerto destino = vuelo.getAeropuertoDestino();

            double distanciaX = destino.getLatitud() - origen.getLatitud();
            double distanciaY = destino.getLongitud() - origen.getLongitud();

            double horasVuelo = Math.sqrt(distanciaX * distanciaX + distanciaY * distanciaY);
            tiempoTotal += horasVuelo;
            horaLlegada = vuelo.getHoraLlegadaDestino();
        }

        // Verifica si la hora de llegada excede el límite máximo
        /*
        if (horaLlegada != null && horaLlegada.getHour() > horaMaxima) {
            return Integer.MAX_VALUE; // Asignamos un valor alto para indicar que esta ruta no es válida
        }

         */

        // Podrías definir la energía como el tiempo total de vuelo, número de escalas, etc.
        return tiempoTotal;
    }

    private List<Vuelo> obtenerVuelosDesdeAeropuerto(Aeropuerto aeropuerto, ArrayList<Vuelo> vuelos) {
        // Filtrar los vuelos que parten del aeropuerto dado
        return vuelos.stream()
                .filter(vuelo -> vuelo.getAeropuertoOrigen().equals(aeropuerto))
                .collect(Collectors.toList());
    }

    private boolean aceptarSolucion(double energiaActual, double energiaVecina, double temperatura) {
        // Función de aceptación probabilística
        // Implementa la función de aceptación probabilística (criterio de Metropolis)
        // Se acepta la solución si la energía de la solución vecina es menor o según la probabilidad
        if (energiaVecina < energiaActual) {
            return true; // Acepta la solución vecina si su energía es menor
        } else {
            // Calcula la probabilidad de aceptación según la temperatura
            double probabilidad = Math.exp((energiaActual - energiaVecina) / temperatura);
            // Genera un número aleatorio entre 0 y 1
            double aleatorio = Math.random();
            // Acepta la solución vecina si el número aleatorio es menor que la probabilidad
            return aleatorio < probabilidad;
        }
    }

    private int calculaHorasMax(Aeropuerto origen, Aeropuerto destino){
        String nombreOrigen = origen.getNombre();
        String nombreDestino = destino.getNombre();
        //int tiempo = nombreOrigen.substring(0,1).equals(nombreDestino.substring(0,1))?24:48;
        return nombreOrigen.substring(0,1).equals(nombreDestino.substring(0,1))?24:48;

        //Horarios
        /*
        int gmtOrigen = Integer.parseInt(origen.getHorario());
        int gmtDestino = Integer.parseInt(destino.getHorario());
        return tiempo - gmtOrigen + gmtDestino;

         */
    }

    private boolean esMismoDia (Vuelo vuelo){
        //Obtenemos los horarios de cada uno
        int gmtOrigen = Integer.parseInt(vuelo.getAeropuertoOrigen().getHorario());
        int gmtDestino = Integer.parseInt(vuelo.getAeropuertoDestino().getHorario());

        //Pasamos la hora de origen a la hora en la ciudad de destino
        LocalDateTime horaDeOrigenADestino = vuelo.getHoraSalidaOrigen().plusHours(gmtDestino - gmtOrigen);
        return vuelo.getHoraLlegadaDestino().compareTo(horaDeOrigenADestino) > 0 ;
    }
}
