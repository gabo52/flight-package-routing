package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import pe.edu.pucp.redex.model.converters.LocalDateTimeAttributeConverter;

import java.util.Objects;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name="Aeropuerto")
public class Aeropuerto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aeropuerto")
    private int idAeropuerto;
    @Column(name = "horario")
    private String horario;
    @Column(name = "nombre")
    private String nombre;
    @Column(name="codigo")
    private String codigo;
    @Column(name="capacidad_total_almacen")
    private int capacidadTotalAlmacen;
    @Column(name="latitud")
    private double latitud;
    @Column(name="longitud")
    private double longitud;
    @ManyToOne
    @JoinColumn(name = "id_ciudad")
    private Ciudad ciudad;
    @Column(name="continente")
    private  String continente;
    @Column(name="pais")
    private  String pais;
    @Column(name="activo")
    private boolean activo = true;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "aeropuerto_capacidades", joinColumns = @JoinColumn(name = "id_aeropuerto"))
    @MapKeyColumn(name = "hora")
    @Column(name = "capacidad_usada")
    private Map<LocalDateTime,Integer> almacenamientoPorIntervalo = new HashMap<>();
    public Map<LocalDateTime, Integer> getAlmacenamientoPorIntervalo() {
        return almacenamientoPorIntervalo;
    }

    public void setAlmacenamientoPorIntervalo(Map<LocalDateTime, Integer> almacenamientoPorIntervalo) {
        this.almacenamientoPorIntervalo = almacenamientoPorIntervalo;
    }

    public void setCiudad(Ciudad ciudad) {
        this.ciudad = ciudad;
    }

    public Aeropuerto(Aeropuerto aeropuerto) {
        this.idAeropuerto = aeropuerto.idAeropuerto;
        this.horario = aeropuerto.horario;
        this.nombre = aeropuerto.nombre;
        this.codigo = aeropuerto.codigo;
        this.capacidadTotalAlmacen = aeropuerto.capacidadTotalAlmacen;
        this.latitud = aeropuerto.latitud;
        this.longitud = aeropuerto.longitud;
        this.ciudad = aeropuerto.ciudad;
        this.pais = aeropuerto.pais;
        this.activo = aeropuerto.activo;
        this.continente = "holaa";
    }

    public Aeropuerto(int idAeropuerto, String horario, String nombre, String codigo, int capacidadTotalAlmacen, double latitud, double longitud, boolean activo, String continente, String pais) {
        this.idAeropuerto = idAeropuerto;
        this.horario = horario;
        this.nombre = nombre;
        this.codigo = codigo;
        this.capacidadTotalAlmacen = capacidadTotalAlmacen;
        this.latitud = latitud;
        this.longitud = longitud;
        this.activo = activo;
        this.continente = continente;
        this.ciudad = null;
        this.pais = pais;
        this.almacenamientoPorIntervalo = new HashMap<>();
    }

    public Aeropuerto(@JsonProperty("codigo") String codigo) {
        this.idAeropuerto = 0;
        this.horario = "";
        this.nombre = "";
        this.codigo = codigo;
        this.capacidadTotalAlmacen = 0;
        this.latitud = 0;
        this.longitud = 0;
        this.ciudad = null;
        this.activo = true;
        this.pais = "";
        this.continente = "";
    }

    public Aeropuerto() {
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

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    @Override
    public String toString() {
        return "Aeropuerto{" +
                "idAeropuerto=" + idAeropuerto +
                ", horario='" + horario + '\'' +
                ", nombre='" + nombre + '\'' +
                ", codigo='" + codigo + '\'' +
                ", capacidadTotalAlmacen=" + capacidadTotalAlmacen +
                ", latitud=" + latitud +
                ", longitud=" + longitud +
                ", ciudad=" + ciudad +
                ", activo=" + activo +
                ", continente='" + continente +
                '}';
    }

    private String generarIntervaloMinuto(LocalDateTime tiempo) {
        int hora = tiempo.getHour();
        int minuto = tiempo.getMinute();
        return tiempo.toLocalDate().toString() + " " + hora + ":" + (minuto < 10 ? "0" + minuto : minuto);
    }

    private String generarIntervalo(LocalDateTime tiempo) {
        int hora = tiempo.getHour();
        return tiempo.toLocalDate().toString() + " " + hora + ":00";
    }


    // Verificar la disponibilidad en el intervalo para una cantidad específica de paquetes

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
        LocalDateTime tiempoBase = LocalDateTime.of(tiempoActual.getYear(),tiempoActual.getMonth(),
                tiempoActual.getDayOfMonth(), tiempoActual.getHour(), 0, 0);
        while (!tiempoActual.isAfter(hasta)) {
            almacenamientoPorIntervalo.merge(tiempoBase, cantidadPaquetes, Integer::sum);
            tiempoActual = tiempoActual.plusHours(1);
            tiempoBase = tiempoBase.plusHours(1);
        }
    }

}
