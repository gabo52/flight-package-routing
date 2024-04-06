package pe.edu.pucp.redex.model;

public class Ciudad {
    private final int idCiudad;
    private final String nombre;
    private final String nombreCorto;

    private final Pais pais;
    private final Continente continente;
    private final boolean activo;

    public Ciudad(int idCiudad, String nombre, String nombreCorto, Pais pais, Continente continente, boolean activo) {
        this.idCiudad = idCiudad;
        this.nombre = nombre;
        this.nombreCorto = nombreCorto;
        this.pais = pais;
        this.continente = continente;
        this.activo = activo;
    }

    public int getIdCiudad() {
        return idCiudad;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombreCorto() {
        return nombreCorto;
    }

    public boolean isActivo() {
        return activo;
    }

    public Continente getContinente() {
        return continente;
    }

    public Pais getPais() {
        return pais;
    }
}
