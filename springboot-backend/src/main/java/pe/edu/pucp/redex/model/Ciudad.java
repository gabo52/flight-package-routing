package pe.edu.pucp.redex.model;

import jakarta.persistence.*;

@Entity
@Table(name="Ciudad")
public class Ciudad {
    @Id
    @Column(name="id_ciudad")
    private int idCiudad;
    @Column(name="nombre")
    private String nombre;
    @Column(name="nombreCorto")
    private String nombreCorto;

    @ManyToOne
    @JoinColumn(name = "id_pais")
    private Pais pais;
    @ManyToOne
    @JoinColumn(name = "id_continente")
    private Continente continente;
    @Column(name="activo")
    private boolean activo;

    public void setContinente(Continente continente) {
        this.continente = continente;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }

    public Ciudad(int idCiudad, String nombre, String nombreCorto, Pais pais, Continente continente, boolean activo) {
        this.idCiudad = idCiudad;
        this.nombre = nombre;
        this.nombreCorto = nombreCorto;
        this.pais = pais;
        this.continente = continente;
        this.activo = activo;
    }

    public Ciudad() {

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
