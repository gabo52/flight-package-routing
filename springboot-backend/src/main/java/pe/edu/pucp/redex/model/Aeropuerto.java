package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Aeropuerto {
    private int idAeropuerto;
    private String horario;
    private String nombre;
    private String codigo;
    private int capacidadTotalAlmacen;
    private int capacidadUsadaAlmacen;
    private double latitud;
    private double longitud;
    private final Ciudad ciudad;
    private final boolean activo;
    private  String continente;

    private Map<String,Integer> almacenamientoPorIntervalo;

    public Aeropuerto(Aeropuerto aeropuerto) {
        this.idAeropuerto = aeropuerto.idAeropuerto;
        this.horario = aeropuerto.horario;
        this.nombre = aeropuerto.nombre;
        this.codigo = aeropuerto.codigo;
        this.capacidadTotalAlmacen = aeropuerto.capacidadTotalAlmacen;
        this.capacidadUsadaAlmacen = aeropuerto.capacidadUsadaAlmacen;
        this.latitud = aeropuerto.latitud;
        this.longitud = aeropuerto.longitud;
        this.ciudad = aeropuerto.ciudad;
        this.activo = aeropuerto.activo;
        this.continente = "holaa";

    }

    public Aeropuerto(@JsonProperty("idAeropuerto") int idAeropuerto,
                      @JsonProperty("horario") String horario,
                      @JsonProperty("nombre") String nombre,
                      @JsonProperty("codigo") String codigo,
                      @JsonProperty("capacidadTotalAlmacen") int capacidadTotalAlmacen,
                      @JsonProperty("capacidadUsadaAlmacen") int capacidadUsadaAlmacen,
                      @JsonProperty("latitud")double latitud,
                      @JsonProperty("longitud")double longitud,
                      @JsonProperty("activo") boolean activo,
                      @JsonProperty("string") String continente) {
        this.idAeropuerto = idAeropuerto;
        this.horario = horario;
        this.nombre = nombre;
        this.codigo = codigo;
        this.capacidadTotalAlmacen = capacidadTotalAlmacen;
        this.capacidadUsadaAlmacen = capacidadUsadaAlmacen;
        this.latitud = latitud;
        this.longitud = longitud;
        this.continente = continente;
        this.ciudad = null;
        this.activo = activo;
        this.almacenamientoPorIntervalo = new HashMap<>();
    }

    public Aeropuerto(@JsonProperty("codigo") String codigo) {
        this.idAeropuerto = 0;
        this.horario = "";
        this.nombre = "";
        this.codigo = codigo;
        this.capacidadTotalAlmacen = 0;
        this.capacidadUsadaAlmacen = 0;
        this.latitud = 0;
        this.longitud = 0;
        this.ciudad = null;
        this.activo = true;
        this.continente = "";
    }

    public Aeropuerto() {
        this.ciudad = null;
        this.activo = true;
        this.continente = "";
    }

    public int getIdAeropuerto() {
        return idAeropuerto;
    }

    public void setIdAeropuerto(int idAeropuerto) {
        this.idAeropuerto = idAeropuerto;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getCapacidadTotalAlmacen() {
        return capacidadTotalAlmacen;
    }

    public void setCapacidadTotalAlmacen(int capacidadTotalAlmacen) {
        this.capacidadTotalAlmacen = capacidadTotalAlmacen;
    }

    public int getCapacidadUsadaAlmacen() {
        return capacidadUsadaAlmacen;
    }

    public void setCapacidadUsadaAlmacen(int capacidadUsadaAlmacen) {
        this.capacidadUsadaAlmacen = capacidadUsadaAlmacen;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public Ciudad getCiudad() {
        return ciudad;
    }

    public boolean isActivo() {
        return activo;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Aeropuerto otroAeropuerto = (Aeropuerto) o;
        return codigo.equals(otroAeropuerto.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
    public String getContinente() {
        return continente;
    }

    public void setContinente(String continente) {
        this.continente = continente;
    }
    @Override
    public String toString() {
        return "Aeropuerto{" +
                "idAeropuerto=" + idAeropuerto +
                ", horario='" + horario + '\'' +
                ", nombre='" + nombre + '\'' +
                ", codigo='" + codigo + '\'' +
                ", capacidadTotalAlmacen=" + capacidadTotalAlmacen +
                ", capacidadUsadaAlmacen=" + capacidadUsadaAlmacen +
                ", latitud=" + latitud +
                ", longitud=" + longitud +
                ", ciudad=" + ciudad +
                ", activo=" + activo +
                ", continente='" + continente +
                '}';
    }

    private String generarIntervalo(LocalDateTime tiempo) {
        int hora = tiempo.getHour();
        return tiempo.toLocalDate().toString() + " " + hora + ":00";
    }

    // Verificar la disponibilidad en el intervalo para una cantidad específica de paquetes
    public boolean verificarDisponibilidadAlmacenamiento(LocalDateTime desde, LocalDateTime hasta, int cantidadPaquetes) {
        LocalDateTime tiempoActual = desde;
        while (!tiempoActual.isAfter(hasta)) {
            String intervalo = generarIntervalo(tiempoActual);
            int paquetesAlmacenados = almacenamientoPorIntervalo.getOrDefault(intervalo, 0);
            if (paquetesAlmacenados + cantidadPaquetes > capacidadTotalAlmacen) {
                return false;  // No hay suficiente espacio disponible
            }
            tiempoActual = tiempoActual.plusHours(1);
        }
        return true;
    }

    // Actualiza el registro de almacenamiento cuando se programa un vuelo
    public void registrarAlmacenamiento(LocalDateTime desde, LocalDateTime hasta, int cantidadPaquetes) {
        LocalDateTime tiempoActual = desde;
        while (!tiempoActual.isAfter(hasta)) {
            String intervalo = generarIntervalo(tiempoActual);
            almacenamientoPorIntervalo.merge(intervalo, cantidadPaquetes, Integer::sum);
            tiempoActual = tiempoActual.plusHours(1);
        }
    }

}
