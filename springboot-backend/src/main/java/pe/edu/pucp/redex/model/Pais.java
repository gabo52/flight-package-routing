package pe.edu.pucp.redex.model;


import jakarta.persistence.*;

@Entity
@Table
public class Pais {
    @Id
    @Column(name="id_pais")
    private int idPais;
    @Column(name="nombre")
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "id_continente")
    private Continente continente;
    @Column(name="activo")
    private boolean activo;

    public Pais() {

    }

    public Pais(int idPais, String nombre, Continente continente, boolean activo) {
        this.idPais = idPais;
        this.nombre = nombre;
        this.continente = continente;
        this.activo = activo;
    }
    public void setContinente(Continente continente) {
        this.continente = continente;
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
