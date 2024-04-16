package pe.edu.pucp.redex.model;

public class TipoUsuario {
    private int idTipoUsuario;
    private String nombre;
    private boolean activo;


    public TipoUsuario(int idTipoUsuario, String nombre, boolean activo) {
        this.idTipoUsuario = idTipoUsuario;
        this.nombre = nombre;
        this.activo = activo;
    }

    public int getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }
}
