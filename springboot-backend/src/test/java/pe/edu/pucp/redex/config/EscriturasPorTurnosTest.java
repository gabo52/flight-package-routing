package pe.edu.pucp.redex.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EscriturasPorTurnosTest {
    @Test
    void avisaSiElTurnoTardaDemasiadoYLoLiberaAlTerminar() throws Throwable {
        EscriturasPorTurnos turnos = new EscriturasPorTurnos(Duration.ofMillis(100));
        CountDownLatch empezada = new CountDownLatch(1);
        CountDownLatch terminar = new CountDownLatch(1);
        ProceedingJoinPoint larga = mock(ProceedingJoinPoint.class);
        when(larga.proceed()).thenAnswer(llamada -> {
            empezada.countDown();
            terminar.await();
            throw new IllegalStateException("fallo dentro del turno");
        });
        ProceedingJoinPoint corta = mock(ProceedingJoinPoint.class);
        when(corta.proceed()).thenReturn("hecho");

        try (ExecutorService hilo = Executors.newSingleThreadExecutor()) {
            Future<?> primera = hilo.submit(() -> assertThrows(IllegalStateException.class,
                    () -> turnos.ejecutarEnSuTurno(larga)));
            empezada.await();

            ResponseStatusException ocupado = assertThrows(ResponseStatusException.class,
                    () -> turnos.ejecutarEnSuTurno(corta));
            assertEquals(503, ocupado.getStatusCode().value());

            terminar.countDown();
            primera.get();
        }
        assertEquals("hecho", turnos.ejecutarEnSuTurno(corta), "Un fallo no debe retener el turno");
    }
}
