package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Aeropuerto {
    private final int idAeropuerto;
    private final String horario;
    private final String nombre;
    private final String codigo;
    private final int capacidadTotalAlmacen;
    private final int capacidadUsadaAlmacen;
    private final double latitud;
    private final double longitud;

    private final Ciudad ciudad;
    private final boolean activo;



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
    }

    public int getIdAeropuerto() {
        return idAeropuerto;
    }

    public String getHorario() {
        return horario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getCapacidadTotalAlmacen() {
        return capacidadTotalAlmacen;
    }

    public int getCapacidadUsadaAlmacen() {
        return capacidadUsadaAlmacen;
    }

    public boolean isActivo() {
        return activo;
    }

    public Ciudad getCiudad() {
        return ciudad;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }
}
