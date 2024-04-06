package pe.edu.pucp.redex.model;

public class Usuario {
    private final int idUsuario;
    private final String username;
    private final String password;
    private final String nombres;
    private final String apellidos;
    private final String correoElectronico;
    private final TipoUsuario tipoUsuario;
    private final boolean activo;

    public Usuario(int idUsuario, String username, String password, String nombres, String apellidos,
                   String correoElectronico, TipoUsuario tipoUsuario, boolean activo) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.password = password;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correoElectronico = correoElectronico;
        this.tipoUsuario = tipoUsuario;
        this.activo = activo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public boolean isActivo() {
        return activo;
    }


}
