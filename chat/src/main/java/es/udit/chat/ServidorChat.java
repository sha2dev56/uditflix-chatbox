package es.udit.chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/** Servidor TCP: espera clientes y crea un hilo para cada uno. */
public class ServidorChat {

    public static final int PUERTO = 8082;

    public static void main(String[] args) throws IOException {
        GestorConversaciones gestor = new GestorConversaciones(); // compartido por todos

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor TCP escuchando en el puerto " + PUERTO);
            while (true) {
                Socket socket = servidor.accept(); // bloquea hasta que llega un cliente
                new Thread(new ManejadorConexion(socket, gestor)).start();
            }
        }
    }
}