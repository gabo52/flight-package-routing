package pe.edu.pucp.redex.model;

public class Pais {
    private final int idPais;
    private final String nombre;
    private final Continente continente;
    private final boolean activo;

    public Pais(int idPais, String nombre, Continente continente, boolean activo) {
        this.idPais = idPais;
        this.nombre = nombre;
        this.continente = continente;
        this.activo = activo;
    }

    public int getIdPais() {
        return idPais;
    }

    public String getNombre() {
        return nombre;
    }

    public Continente getContinente() {
        return continente;
    }

    public boolean isActivo() {
        return activo;
    }
}
