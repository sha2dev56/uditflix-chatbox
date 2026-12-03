package es.udit.chat;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Guarda quién está en cada conversación y reparte los mensajes.
 * Lo usan varios hilos a la vez, así que sus datos deben ser seguros.
 * No sabe nada de sockets: solo conoce la interfaz CanalCliente.
 */
public class GestorConversaciones {

    // Clave: id de la conversación. Valor: clientes unidos a ella.
    private final Map<String, Set<CanalCliente>> conversaciones = new ConcurrentHashMap<>();

    // Contador seguro entre hilos para no repetir ids.
    private final AtomicLong contadorMensajes = new AtomicLong();

    public void unir(String conversacionId, CanalCliente cliente) {
        // computeIfAbsent es atómico: solo se crea un conjunto por conversación.
        conversaciones
                .computeIfAbsent(conversacionId, id -> ConcurrentHashMap.newKeySet())
                .add(cliente);
    }

    public void salir(String conversacionId, CanalCliente cliente) {
        Set<CanalCliente> clientes = conversaciones.get(conversacionId);
        if (clientes != null) {
            clientes.remove(cliente);
        }
    }

    public void salirDeTodas(CanalCliente cliente) {
        for (Set<CanalCliente> clientes : conversaciones.values()) {
            clientes.remove(cliente);
        }
    }

    public boolean estaUnido(String conversacionId, CanalCliente cliente) {
        Set<CanalCliente> clientes = conversaciones.get(conversacionId);
        return clientes != null && clientes.contains(cliente);
    }

    /**
     * Crea el mensaje (el servidor pone id y fecha) y lo envía a los unidos.
     * Limitación: con varios hilos publicando, no todos los clientes tienen
     * garantizado el mismo orden de llegada.
     */
    public Mensaje publicar(String conversacionId, String emisorId, String texto) {
        long numero = contadorMensajes.incrementAndGet();
        Mensaje mensaje = new Mensaje(
                "msg-" + numero, conversacionId, emisorId, texto, Instant.now().toString());
        String json = Protocolo.mensajeJson(mensaje);

        for (CanalCliente cliente : conversaciones.getOrDefault(conversacionId, Set.of())) {
            try {
                cliente.enviar(json);
            } catch (RuntimeException e) {
                // Si un cliente falla, los demás deben recibir el mensaje igualmente.
                System.err.println("No se pudo enviar a un cliente: " + e.getMessage());
            }
        }
        return mensaje;
    }
}