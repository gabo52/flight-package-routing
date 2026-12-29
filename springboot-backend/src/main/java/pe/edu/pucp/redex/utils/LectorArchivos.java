package pe.edu.pucp.redex.utils;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.pucp.redex.algorithm.HaversineCalculator;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Vuelo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class LectorArchivos {
    public static ArrayList<Aeropuerto> LeerAeropuertos(String nombreArchivo) {
        ArrayList<Aeropuerto> listaAeropuertos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("\\s+");
                //System.out.println("-----");
                //System.out.println(partes.length);
                //System.out.println("Partes: ");
                //System.out.println(partes[0] + " " + partes[1] + " " + partes[2] + " " + partes[3] + " " + partes[4]
                //        + " " + partes[5] + " " + partes[6] + " " + partes[7] + " " + partes[8]);
                //System.out.println("-----");
                if (partes.length >= 8) {
                    int idAeropuerto = Integer.parseInt(partes[0]);
                    String codigoIATA = partes[1];
                    String ciudad = "";
                    String pais = "";
                    String codigoICAO = "";
                    String continente = "";
                    int gmt = 0;
                    double latitud = 0.0;
                    double longitud = 0.0;
                    int capacidad = 0;
                    if (partes.length > 9) {
                        // Para ciudades con mas de palabra
                        StringBuilder ciudadStringBuilder = new StringBuilder();
                        for (int i = 2; i <= 2 + partes.length - 10; i++) {
                            ciudadStringBuilder.append(partes[i]).append(" ");
                        }
                        ciudad = ciudadStringBuilder.toString().trim();
                        pais = partes[3 + partes.length - 10];
                        codigoICAO = partes[4 + partes.length - 10];
                        String gmtStr = partes[5 + partes.length - 10];
                        capacidad = 850;
                        gmt = Integer.parseInt(gmtStr.substring(0, 1) + partes[5 + partes.length - 10].substring(1)); // Agrega el signo al valor gmt
                        latitud = Double.parseDouble(partes[7 + partes.length - 10]);
                        longitud = Double.parseDouble(partes[8 + partes.length - 10]);
                        continente = partes[9 + partes.length - 10];

                    } else {
                        ciudad = partes[2];
                        pais = partes[3];
                        codigoICAO = partes[4];
                        String gmtStr = partes[5];
                        capacidad = 850;
                        gmt = Integer.parseInt(gmtStr.substring(0, 1) + partes[5].substring(1)); // Agrega el signo al valor gmt
                        latitud = Double.parseDouble(partes[7]);
                        longitud = Double.parseDouble(partes[8]);
                        continente = partes[9];

                    }
                    //System.out.println(codigoIATA + " " + ciudad + " " + pais + " " + codigoICAO + " " + gmt + " " + latitud + " " + longitud);

                    //Aumento de capacidad en 1000
                    Aeropuerto aeropuerto = new Aeropuerto(idAeropuerto, Integer.toString(gmt), ciudad, codigoIATA, capacidad, latitud, longitud, true, continente, pais);
                    //System.out.println(continente);
                    listaAeropuertos.add(aeropuerto);
                } else {
                    System.err.println("La línea no tiene suficientes campos: " + linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return null;
        } catch (NumberFormatException e) {
            System.err.println("Error al convertir datos: " + e.getMessage());
            return null;
        }

        return listaAeropuertos;
    }
    public static ArrayList<Vuelo> LeerPlanesVuelo(String nombreArchivo,ArrayList<Aeropuerto> aeropuertos) {
        ArrayList<Vuelo> listaPlanesVuelo = new ArrayList<>();
        int i = 0;
        LocalDate fecha = LocalDate.now(); // Fecha fija que se usará para todas las entradas
        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("-");
                if (partes.length == 5) {
                    String ciudadOrigen = partes[0];
                    String ciudadDestino = partes[1];
                    LocalTime horaOrigenTime = LocalTime.parse(partes[2], DateTimeFormatter.ofPattern("HH:mm"));
                    LocalTime horaDestinoTime = LocalTime.parse(partes[3], DateTimeFormatter.ofPattern("HH:mm"));
                    LocalDateTime horaOrigen = LocalDateTime.of(fecha, horaOrigenTime);
                    LocalDateTime horaDestino = LocalDateTime.of(fecha, horaDestinoTime);

                    if(horaDestino.isBefore(horaOrigen)){
                        horaDestino = horaDestino.plusDays(1);
                    }


                    int capacidadCarga = Integer.parseInt(partes[4]);
                    Aeropuerto aeropuertoOrigen = obtenerAeropuerto(ciudadOrigen,aeropuertos);
                    Aeropuerto aeropuertoDestino = obtenerAeropuerto(ciudadDestino,aeropuertos);
                    double distancia = HaversineCalculator.calcularDistanciaHaversine(
                            aeropuertoOrigen.getLatitud(),aeropuertoOrigen.getLongitud(),
                            aeropuertoDestino.getLatitud(),aeropuertoDestino.getLongitud()
                    );
                    Vuelo vuelo = new Vuelo(++i, distancia, aeropuertoOrigen, aeropuertoDestino, horaOrigen, horaDestino, capacidadCarga, 0, true);
                    listaPlanesVuelo.add(vuelo);
                } else {
                    System.err.println("La línea no tiene el formato correcto: " + linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return null;
        } catch (NumberFormatException e) {
            System.err.println("Error al convertir datos: " + e.getMessage());
            return null;
        }

        return listaPlanesVuelo;
    }

    public static Aeropuerto obtenerAeropuerto(String ciudad,ArrayList<Aeropuerto> aeropuertos){
        Aeropuerto nuevoAeropuerto = null;
        for(Aeropuerto aeropuerto: aeropuertos){
            if(aeropuerto.getCodigo().equals(ciudad)){
                nuevoAeropuerto = new Aeropuerto();
                nuevoAeropuerto.setCodigo(aeropuerto.getCodigo());
                nuevoAeropuerto.setLatitud(aeropuerto.getLatitud());
                nuevoAeropuerto.setLongitud(aeropuerto.getLongitud());
                nuevoAeropuerto.setNombre(aeropuerto.getNombre());
                nuevoAeropuerto.setCapacidadTotalAlmacen(aeropuerto.getCapacidadTotalAlmacen());
                nuevoAeropuerto.setIdAeropuerto(aeropuerto.getIdAeropuerto());
                nuevoAeropuerto.setHorario(aeropuerto.getHorario());
                nuevoAeropuerto.setContinente(aeropuerto.getContinente());
            }

        }
        if(nuevoAeropuerto == null){
            System.out.println("No se encontro la ciudad " + ciudad);
        }
        return nuevoAeropuerto;
    }
    public static ArrayList<Envio> LeerEnvios(String nombreArchivo, ArrayList<Aeropuerto> aeropuertos) {
        ArrayList<Envio> listaEnvios = new ArrayList<>();
        int i = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("-");
                if (partes.length == 5) {
                    String ciudadOrigen = partes[0];
                    String idEnvio = partes[1];
                    LocalDateTime fechaHoraEnvio = LocalDateTime.parse(partes[2] + "-" + partes[3], DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm"));
                    String ciudadDestino = partes[4].substring(0, partes[4].indexOf(':'));
                    int cantidadPaquetes = Integer.parseInt(partes[4].substring(partes[4].indexOf(':') + 1));
                    LocalDateTime horaRealLlegadaDestino = LocalDateTime.of(2024, 4, 24, 12, 30, 0);
                    LocalDateTime horaEstimadaLlegada;
                    Aeropuerto aeropuertoOrigen = obtenerAeropuerto(ciudadOrigen, aeropuertos);
                    Aeropuerto aeropuertoDestino = obtenerAeropuerto(ciudadDestino, aeropuertos);
                    int diferenciaHorariaOrigen = Integer.parseInt(aeropuertoOrigen.getHorario());
                    int diferenciaHorariaDestino = Integer.parseInt(aeropuertoDestino.getHorario());
                    //System.out.println("Aeropuerto origen: " + aeropuertoOrigen.getContinente());
                    // Si ambos continentes son iguales eteamos el envio como intercontinental
                    boolean intercontinental = !aeropuertoOrigen.getContinente().equals(aeropuertoDestino.getContinente());
                    LocalDateTime horaCreacion = LocalDateTime.now(ZoneOffset.UTC) ;
                    if(intercontinental){
                        horaEstimadaLlegada = fechaHoraEnvio.plusDays(2);
                    }else{
                        horaEstimadaLlegada = fechaHoraEnvio.plusDays(1);
                    }
                    fechaHoraEnvio = fechaHoraEnvio.plusHours(-diferenciaHorariaOrigen);
                    horaEstimadaLlegada = horaEstimadaLlegada.plusHours(-diferenciaHorariaDestino);
                    if (aeropuertoOrigen != null && aeropuertoDestino != null) {
                        Envio envio = new Envio(
                                "TRACK", String.valueOf(Integer.parseInt(idEnvio)),
                                cantidadPaquetes, aeropuertoOrigen, fechaHoraEnvio, aeropuertoDestino,
                                horaRealLlegadaDestino, horaEstimadaLlegada,
                                "Estado", true, intercontinental, horaCreacion);
                        listaEnvios.add(envio);
                    } else {
                        System.err.println("Error al obtener aeropuertos para el envío: " + linea);
                    }
                } else {
                    System.err.println("La línea no tiene el formato correcto: " + linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return null;
        } catch (NumberFormatException | DateTimeParseException e) {
            System.err.println("Error al convertir datos: " + e.getMessage());
            return null;
        }
        Collections.sort(listaEnvios, new Comparator<Envio>() {
            @Override
            public int compare(Envio envio1, Envio envio2) {
                return envio1.getHoraRealSalidaOrigen().compareTo(envio2.getHoraRealSalidaOrigen());
            }
        });
        return listaEnvios;
    }

    public static Envio leerEnvioDesdeLinea(String linea, List<Aeropuerto> aeropuertos){
        String [] partes = linea.split("-");
        if(partes.length == 5){
            String ciudadOrigen = partes[0];
            String idEnvio = partes[1];
            LocalDateTime fechaHoraEnvio = LocalDateTime.parse(partes[2] + "-" + partes[3], DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm"));
            String ciudadDestino = partes[4].substring(0, partes[4].indexOf(':'));
            int cantidadPaquetes = Integer.parseInt(partes[4].substring(partes[4].indexOf(':') + 1));
            if (cantidadPaquetes < 1 || ciudadOrigen.equals(ciudadDestino)) {
                throw new IllegalArgumentException("Envío sin paquetes o con el mismo origen y destino: " + linea);
            }
            LocalDateTime horaRealLlegadaDestino = LocalDateTime.of(2024, 4, 24, 12, 30, 0);
            LocalDateTime horaEstimadaLlegada;
            Aeropuerto aeropuertoOrigen = obtenerAeropuerto(ciudadOrigen, (ArrayList<Aeropuerto>) aeropuertos);
            Aeropuerto aeropuertoDestino =  obtenerAeropuerto(ciudadDestino, (ArrayList<Aeropuerto>) aeropuertos);
            int diferenciaHorariaOrigen = Integer.parseInt(aeropuertoOrigen.getHorario());
            int diferenciaHorariaDestino = Integer.parseInt(aeropuertoDestino.getHorario());
            //System.out.println("Aeropuerto origen: " + aeropuertoOrigen.getContinente());
            // Si ambos continentes son iguales eteamos el envio como intercontinental
            boolean intercontinental = !aeropuertoOrigen.getContinente().equals(aeropuertoDestino.getContinente());
            LocalDateTime horaCreacion = LocalDateTime.now(ZoneOffset.UTC) ;
            if(intercontinental){
                horaEstimadaLlegada = fechaHoraEnvio.plusDays(2);
            }else{
                horaEstimadaLlegada = fechaHoraEnvio.plusDays(1);
            }
            fechaHoraEnvio = fechaHoraEnvio.plusHours(-diferenciaHorariaOrigen);
            horaEstimadaLlegada = horaEstimadaLlegada.plusHours(-diferenciaHorariaDestino);

            if (aeropuertoOrigen != null || aeropuertoDestino != null) {
                Envio envio = new Envio(
                        "TRACK", String.valueOf(Integer.parseInt(idEnvio)),
                        cantidadPaquetes, aeropuertoOrigen, fechaHoraEnvio, aeropuertoDestino,
                        horaRealLlegadaDestino, horaEstimadaLlegada,
                        "Pendiente", true, intercontinental, horaCreacion);
                return envio;
            } else {
                System.err.println("Error al obtener aeropuertos para el envío: " + linea);
            }
        }else {
            System.err.println("La línea no tiene el formato correcto: " + linea);
        }
        return null;
    }
    public static List<Envio>  LeerEnviosMultipartfile(MultipartFile file,List<Aeropuerto> aeropuertos){
        try(BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))){
            List<Envio> enviosNoProcesados = new ArrayList<>();
            String linea;
            while((linea = br.readLine())!= null){
                Envio envioDesdeLinea = leerEnvioDesdeLinea(linea,aeropuertos);
                if(envioDesdeLinea != null){
                    enviosNoProcesados.add(envioDesdeLinea);
                }
            }
            return enviosNoProcesados;
        }catch (Exception e){
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return null;
        }
    }
}
