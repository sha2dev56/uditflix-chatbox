package es.udit.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Atiende a UN cliente en su propio hilo. */
public class ManejadorConexion implements Runnable, CanalCliente {

    private final Socket socket;
    private final GestorConversaciones gestor;
    private PrintWriter salida;
    private String usuarioId;

    public ManejadorConexion(Socket socket, GestorConversaciones gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    @Override
    public void run() {
        try (socket) {
            try {
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                salida = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                String linea;
                // readLine() bloquea este hilo; devuelve null cuando el cliente cierra.
                while ((linea = entrada.readLine()) != null) {
                    procesar(linea);
                }
            } finally {
                // Pase lo que pase, el cliente sale de las conversaciones.
                gestor.salirDeTodas(this);
                System.out.println("Cliente desconectado: " + usuarioId);
            }
        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }

    private void procesar(String linea) {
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

    // synchronized: dos hilos escribiendo a la vez en el mismo socket mezclarían líneas.
    @Override
    public synchronized void enviar(String json) {
        salida.println(json);
    }
}