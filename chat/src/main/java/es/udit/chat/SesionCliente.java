package es.udit.chat;

import java.util.function.Consumer;

/**
 * La lógica de UN cliente: decide qué hacer con cada evento.
 * No sabe de redes: para escribir al cliente usa la función que recibe.
 */
public class SesionCliente implements CanalCliente {

    private final GestorConversaciones gestor;
    private final Consumer<String> escritor;
    private String usuarioId;

    public SesionCliente(GestorConversaciones gestor, Consumer<String> escritor) {
        this.gestor = gestor;
        this.escritor = escritor;
    }

    public void procesar(String linea) {
        try {
            String evento = Protocolo.leerEvento(linea);
            switch (evento) {
                case Protocolo.UNIRSE -> {
                    Protocolo.Unirse unirse = Protocolo.leerUnirse(linea);
                    usuarioId = unirse.usuarioId();
                    gestor.unir(unirse.conversacionId(), this);
                    System.out.println(usuarioId + " se une a " + unirse.conversacionId());
                }
                case Protocolo.ENVIAR -> {
                    Protocolo.Enviar mensaje = Protocolo.leerEnviar(linea);
                    if (!gestor.estaUnido(mensaje.conversacionId(), this)) {
                        enviar(Protocolo.errorJson(Protocolo.NO_PARTICIPANTE,
                                "No estás en esa conversación"));
                        return;
                    }
                    gestor.publicar(mensaje.conversacionId(), usuarioId, mensaje.texto());
                }
                default -> enviar(Protocolo.errorJson(Protocolo.FORMATO_INVALIDO,
                        "Evento desconocido"));
            }
        } catch (ProtocoloException e) {
            enviar(Protocolo.errorJson(e.getCodigo(), e.getMessage()));
        }
    }

    /** Se llama cuando el cliente se desconecta. */
    public void cerrar() {
        gestor.salirDeTodas(this);
        System.out.println("Cliente desconectado: " + usuarioId);
    }

    // synchronized: dos hilos escribiendo a la vez mezclarían los mensajes.
    @Override
    public synchronized void enviar(String json) {
        escritor.accept(json);
    }
}