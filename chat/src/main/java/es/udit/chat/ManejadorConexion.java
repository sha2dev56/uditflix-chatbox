package es.udit.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Transporte TCP: solo lee y escribe líneas del socket de UN cliente. */
public class ManejadorConexion implements Runnable {

    private final Socket socket;
    private final GestorConversaciones gestor;

    public ManejadorConexion(Socket socket, GestorConversaciones gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    @Override
    public void run() {
        try (socket) {
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter salida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            SesionCliente sesion = new SesionCliente(gestor, salida::println);

            try {
                String linea;
                // readLine() bloquea este hilo; devuelve null cuando el cliente cierra.
                while ((linea = entrada.readLine()) != null) {
                    sesion.procesar(linea);
                }
            } finally {
                sesion.cerrar();
            }
        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}