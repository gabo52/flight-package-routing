package pe.edu.pucp.redex.dto.Utils;

import java.time.LocalDateTime;

public class RangoFechasDTO {
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;

    // Getters y setters
    public LocalDateTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalDateTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalDateTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalDateTime horaFin) {
        this.horaFin = horaFin;
    }
}
