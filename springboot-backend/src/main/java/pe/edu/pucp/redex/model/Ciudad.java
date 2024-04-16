package pe.edu.pucp.redex.model;

public class Ciudad {
    private int idCiudad;
    private String nombre;
    private String nombreCorto;

    private Pais pais;
    private Continente continente;
    private boolean activo;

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
