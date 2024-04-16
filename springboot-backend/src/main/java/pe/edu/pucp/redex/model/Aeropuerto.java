package pe.edu.pucp.redex.model;

public class Aeropuerto {
    private final int idAeropuerto;
    private final String horario;
    private final String nombre;
    private final String codigo;
    private final int capacidadTotalAlmacen;
    private final int capacidadUsadaAlmacen;

    private final Ciudad ciudad;
    private final boolean activo;



    public Aeropuerto(int idAeropuerto, String horario, String nombre, String codigo, int capacidadTotalAlmacen, int capacidadUsadaAlmacen, Ciudad ciudad, boolean activo) {
        this.idAeropuerto = idAeropuerto;
        this.horario = horario;
        this.nombre = nombre;
        this.codigo = codigo;
        this.capacidadTotalAlmacen = capacidadTotalAlmacen;
        this.capacidadUsadaAlmacen = capacidadUsadaAlmacen;
        this.ciudad = ciudad;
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
}
