package pe.edu.pucp.redex.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EscriturasPorTurnosTest {
    private static final int MAXIMO_EN_ESPERA = 20;

    @Test
    void conLaColaLlenaRechazaSinEsperar() throws Throwable {
        EscriturasPorTurnos turnos = new EscriturasPorTurnos(Duration.ofSeconds(30));
        CountDownLatch empezada = new CountDownLatch(1);
        CountDownLatch terminar = new CountDownLatch(1);
        ProceedingJoinPoint larga = mock(ProceedingJoinPoint.class);
        when(larga.proceed()).thenAnswer(llamada -> {
            empezada.countDown();
            terminar.await();
            return null;
        });
        ProceedingJoinPoint corta = mock(ProceedingJoinPoint.class);
        List<Thread> enEspera = new ArrayList<>();

        try (ExecutorService hilo = Executors.newSingleThreadExecutor()) {
            hilo.submit(() -> ejecutar(turnos, larga));
            empezada.await();
            try {
                for (int i = 0; i < MAXIMO_EN_ESPERA; i++) {
                    enEspera.add(Thread.ofPlatform().start(() -> ejecutar(turnos, corta)));
                }
                for (Thread espera : enEspera) {
                    while (espera.getState() != Thread.State.TIMED_WAITING) {
                        Thread.sleep(5);
                    }
                }

                assertTimeoutPreemptively(Duration.ofSeconds(10),
                        () -> assertThrows(ResponseStatusException.class, () -> turnos.ejecutarEnSuTurno(corta)));
            } finally {
                terminar.countDown(); // Antes de cerrar el ejecutor, que espera a que termine
            }
        }
        for (Thread espera : enEspera) {
            espera.join();
        }
    }

    private static Object ejecutar(EscriturasPorTurnos turnos, ProceedingJoinPoint peticion) {
        try {
            return turnos.ejecutarEnSuTurno(peticion);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    static class Controlador {
        final CountDownLatch empezada = new CountDownLatch(1);
        final CountDownLatch terminar = new CountDownLatch(1);

        @PostMapping
        public void crear() throws InterruptedException {
            empezada.countDown();
            terminar.await();
        }

        @PutMapping
        public void cambiar() {
        }

        @DeleteMapping
        public void borrar() {
        }

        @GetMapping
        public String consultar() {
            return "hecho";
        }
    }

    @Test
    void esperanTurnoTodasLasEscriturasPeroNoLasConsultas() throws Exception {
        Controlador controlador = new Controlador();
        AspectJProxyFactory fabrica = new AspectJProxyFactory(controlador);
        fabrica.setProxyTargetClass(true);
        fabrica.addAspect(new EscriturasPorTurnos(Duration.ofMillis(100)));
        Controlador conTurnos = fabrica.getProxy();

        try (ExecutorService hilo = Executors.newSingleThreadExecutor()) {
            hilo.submit(() -> {
                conTurnos.crear();
                return null;
            });
            controlador.empezada.await();
            try {
                assertThrows(ResponseStatusException.class, conTurnos::cambiar);
                assertThrows(ResponseStatusException.class, conTurnos::borrar);
                assertEquals("hecho", conTurnos.consultar());
            } finally {
                controlador.terminar.countDown();
            }
        }
    }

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
