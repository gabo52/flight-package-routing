package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    private double f;
    private double g;

    public Aeropuerto(@JsonProperty("idAeropuerto") int idAeropuerto,
                      @JsonProperty("horario") String horario,
                      @JsonProperty("nombre") String nombre,
                      @JsonProperty("codigo") String codigo,
                      @JsonProperty("capacidadTotalAlmacen") int capacidadTotalAlmacen,
                      @JsonProperty("capacidadUsadaAlmacen") int capacidadUsadaAlmacen,
                      @JsonProperty("latitud")double latitud,
                      @JsonProperty("longitud")double longitud,
                      @JsonProperty("activo") boolean activo) {
        this.idAeropuerto = idAeropuerto;
        this.horario = horario;
        this.nombre = nombre;
        this.codigo = codigo;
        this.capacidadTotalAlmacen = capacidadTotalAlmacen;
        this.capacidadUsadaAlmacen = capacidadUsadaAlmacen;
        this.latitud = latitud;
        this.longitud = longitud;
        this.ciudad = null;
        this.activo = activo;
        this.f = Double.POSITIVE_INFINITY;
        this.g = Double.POSITIVE_INFINITY;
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
    }

    public Aeropuerto() {
        this.ciudad = null;
        this.activo = true;
        this.f = Double.POSITIVE_INFINITY;
        this.g = Double.POSITIVE_INFINITY;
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

    public double getF() {
        return f;
    }

    public void setF(double f) {
        this.f = f;
    }

    public double getG() {
        return g;
    }

    public void setG(double g) {
        this.g = g;
    }
    public List<Aeropuerto> getVecinos(List<Vuelo> vuelos) {
        List<Aeropuerto> vecinos = new ArrayList<>();
        List <String> codigosIncluidos =  new ArrayList<>();
        // Obtener todos los vuelos que salen de este aeropuerto
        for (Vuelo vuelo : vuelos) {
            if (vuelo.getAeropuertoOrigen().getCodigo().equals(this.getCodigo())) {
                vecinos.add(vuelo.getAeropuertoDestino());
                codigosIncluidos.add(vuelo.getAeropuertoDestino().getCodigo());
            }
        }
        return vecinos;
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
}
