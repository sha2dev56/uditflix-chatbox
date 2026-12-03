package es.udit.chat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestorConversacionesTest {

    /** Cliente falso: guarda lo que recibe, sin abrir ninguna conexión. */
    private static class CanalFalso implements CanalCliente {
        final List<String> recibidos = new ArrayList<>();

        @Override
        public void enviar(String json) {
            recibidos.add(json);
        }
    }

    @Test
    void soloRecibenLosUnidosALaConversacion() {
        GestorConversaciones gestor = new GestorConversaciones();
        CanalFalso ana = new CanalFalso();
        CanalFalso luis = new CanalFalso();
        gestor.unir("con-general", ana);
        gestor.unir("con-otra", luis);

        gestor.publicar("con-general", "ana", "Hola");

        assertEquals(1, ana.recibidos.size());
        assertEquals(0, luis.recibidos.size());
    }

    @Test
    void quienSaleDejaDeRecibir() {
        GestorConversaciones gestor = new GestorConversaciones();
        CanalFalso ana = new CanalFalso();
        gestor.unir("con-general", ana);

        gestor.salir("con-general", ana);
        gestor.publicar("con-general", "luis", "Hola");

        assertFalse(gestor.estaUnido("con-general", ana));
        assertEquals(0, ana.recibidos.size());
    }

    @Test
    void salirDeTodasQuitaAlClienteDeCadaConversacion() {
        GestorConversaciones gestor = new GestorConversaciones();
        CanalFalso ana = new CanalFalso();
        gestor.unir("con-general", ana);
        gestor.unir("con-otra", ana);

        gestor.salirDeTodas(ana);

        assertFalse(gestor.estaUnido("con-general", ana));
        assertFalse(gestor.estaUnido("con-otra", ana));
    }

    @Test
    void unClienteRotoNoImpideQueLosDemasReciban() {
        GestorConversaciones gestor = new GestorConversaciones();
        CanalCliente roto = json -> {
            throw new RuntimeException("conexión cortada");
        };
        CanalFalso ana = new CanalFalso();
        gestor.unir("con-general", roto);
        gestor.unir("con-general", ana);

        gestor.publicar("con-general", "luis", "Hola");

        assertEquals(1, ana.recibidos.size());
    }

    @Test
    void diezHilosPublicandoNoRepitenIds() throws InterruptedException {
        GestorConversaciones gestor = new GestorConversaciones();
        Set<String> ids = ConcurrentHashMap.newKeySet();
        CountDownLatch salida = new CountDownLatch(1);
        List<Thread> hilos = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            Thread hilo = new Thread(() -> {
                try {
                    salida.await(); // todos esperan para empezar a la vez
                } catch (InterruptedException e) {
                    return;
                }
                for (int j = 0; j < 1000; j++) {
                    ids.add(gestor.publicar("con-general", "ana", "Hola").id());
                }
            });
            hilos.add(hilo);
            hilo.start();
        }
        salida.countDown();
        for (Thread hilo : hilos) {
            hilo.join();
        }

        assertEquals(10_000, ids.size());
        assertTrue(ids.contains("msg-10000"));
    }
}