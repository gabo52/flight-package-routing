package pe.edu.pucp.redex.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Atiende de una en una las peticiones que modifican datos, en orden de llegada.
 * Planificar lee la capacidad libre, elige la ruta y guarda la reserva: si dos planificaciones
 * se cruzan, ambas usan la misma capacidad y una borra la reserva de la otra.
 */
@Component
public class EscriturasPorTurnosFilter extends OncePerRequestFilter {
    private static final Set<String> SOLO_LECTURA = Set.of("GET", "HEAD", "OPTIONS");

    private final ReentrantLock turno = new ReentrantLock(true);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // simularColapso no termina nunca, así que retendría el turno para siempre
        return SOLO_LECTURA.contains(request.getMethod())
                || request.getRequestURI().endsWith("/pruebas/simularColapso");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        turno.lock();
        try {
            chain.doFilter(request, response);
        } finally {
            turno.unlock();
        }
    }
}
