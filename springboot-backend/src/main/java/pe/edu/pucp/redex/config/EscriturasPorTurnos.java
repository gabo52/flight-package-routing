package pe.edu.pucp.redex.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Ejecuta de uno en uno, en orden de llegada, los métodos de la API que modifican datos.
 * Planificar lee la capacidad libre, elige la ruta y guarda la reserva: si dos planificaciones
 * se cruzan, ambas usan la misma capacidad y una borra la reserva de la otra.
 * El turno se pide con la petición ya recibida, así que una subida lenta no hace esperar a las demás.
 */
@Aspect
@Component
public class EscriturasPorTurnos {
    private static final int MAXIMO_EN_ESPERA = 20;

    private final ReentrantLock turno = new ReentrantLock(true);
    private final Duration esperaMaxima;

    public EscriturasPorTurnos(@Value("${redex.escrituras.espera-maxima:60s}") Duration esperaMaxima) {
        this.esperaMaxima = esperaMaxima;
    }

    // simularColapso queda fuera porque no tiene condición de parada: retendría el turno para siempre
    @Around("(@annotation(org.springframework.web.bind.annotation.PostMapping)"
            + " || @annotation(org.springframework.web.bind.annotation.PutMapping)"
            + " || @annotation(org.springframework.web.bind.annotation.DeleteMapping))"
            + " && !execution(* pe.edu.pucp.redex.controller.PruebasController.simulacion(..))")
    public Object ejecutarEnSuTurno(ProceedingJoinPoint peticion) throws Throwable {
        if (turno.getQueueLength() >= MAXIMO_EN_ESPERA
                || !turno.tryLock(esperaMaxima.toMillis(), TimeUnit.MILLISECONDS)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servidor está ocupado con otros cambios. Inténtalo de nuevo en un momento.");
        }
        try {
            return peticion.proceed();
        } finally {
            turno.unlock();
        }
    }
}
