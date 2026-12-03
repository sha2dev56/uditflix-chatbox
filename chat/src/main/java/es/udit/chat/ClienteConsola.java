package es.udit.chat;

import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/** Cliente de terminal: un hilo escucha al servidor y el principal lee el teclado. */
public class ClienteConsola {

    private static final String CONVERSACION = "con-general";

    public static void main(String[] args) throws IOException {
        String nombre = args.length > 0 ? args[0] : "anonimo";
        Charset teclado = System.console() != null
                ? System.console().charset() : Charset.defaultCharset();

        try (Socket socket = new Socket("localhost", ServidorChat.PUERTO)) {
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter salida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            Thread escucha = new Thread(() -> {
                try {
                    String linea;
                    while ((linea = entrada.readLine()) != null) {
                        System.out.println(linea);
                    }
                } catch (IOException e) {
                    System.out.println("Conexión cerrada");
                }
            });
            escucha.setDaemon(true); // no impide que el programa termine
            escucha.start();

            JsonObject unirse = new JsonObject();
            unirse.addProperty("evento", Protocolo.UNIRSE);
            unirse.addProperty("conversacionId", CONVERSACION);
            unirse.addProperty("usuarioId", nombre);
            salida.println(unirse);
            System.out.println("Conectado como " + nombre + ". Escribe y pulsa Enter.");

            BufferedReader consola = new BufferedReader(new InputStreamReader(System.in, teclado));
            String texto;
            while ((texto = consola.readLine()) != null) {
                JsonObject enviar = new JsonObject();
                enviar.addProperty("evento", Protocolo.ENVIAR);
                enviar.addProperty("conversacionId", CONVERSACION);
                enviar.addProperty("texto", texto);
                salida.println(enviar);
            }
        }
    }
}