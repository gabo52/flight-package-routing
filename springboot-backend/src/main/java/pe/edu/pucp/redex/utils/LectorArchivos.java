package pe.edu.pucp.redex.utils;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class LectorArchivos {
    public static ArrayList<Aeropuerto> LeerAeropuertos(String nombreArchivo) {
        ArrayList<Aeropuerto> listaAeropuertos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("\\s+");
                if (partes.length >= 8) {
                    int idAeropuerto = Integer.parseInt(partes[0]);
                    String codigoIATA = partes[1];
                    String ciudad = partes[2];
                    String pais = partes[3];
                    String codigoICAO = partes[4];
                    String gmtStr = partes[5];
                    int capacidad = Integer.parseInt(partes[6]);
                    System.out.println();
                    int gmt = Integer.parseInt(gmtStr.substring(0, 1) + partes[5].substring(1)); // Agrega el signo al valor gmt
                    double latitud = Double.parseDouble(partes[7]);
                    double longitud = Double.parseDouble(partes[8]);
                    System.out.println(codigoIATA + " " + ciudad + " " + pais + " " + codigoICAO + " " + gmt + " " + latitud + " " + longitud);

                    Aeropuerto aeropuerto = new Aeropuerto(idAeropuerto, Integer.toString(gmt), ciudad, codigoIATA, capacidad, 0, latitud, longitud, true);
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
    public static ArrayList<Vuelo> LeerPlanesVuelo(String nombreArchivo) {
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
                    int capacidadCarga = Integer.parseInt(partes[4]);
                    System.out.println(ciudadOrigen + " " + ciudadDestino + " " + horaOrigen + " " + horaDestino + " " + capacidadCarga);
                    Vuelo vuelo = new Vuelo(++i, 0, null, null, horaOrigen, horaDestino, capacidadCarga, 0, true);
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



}
