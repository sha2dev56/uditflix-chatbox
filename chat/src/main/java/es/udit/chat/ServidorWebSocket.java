package es.udit.chat;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Transporte WebSocket. Los hilos los gestiona la librería. */
public class ServidorWebSocket extends WebSocketServer {

    private final GestorConversaciones gestor = new GestorConversaciones();
    private final Map<WebSocket, SesionCliente> sesiones = new ConcurrentHashMap<>();

    public ServidorWebSocket(int puerto) {
        super(new InetSocketAddress(puerto));
        setReuseAddr(true);
    }

    @Override
    public void onOpen(WebSocket conexion, ClientHandshake saludo) {
        sesiones.put(conexion, new SesionCliente(gestor, conexion::send));
    }

    @Override
    public void onMessage(WebSocket conexion, String texto) {
        SesionCliente sesion = sesiones.get(conexion);
        if (sesion != null) {
            sesion.procesar(texto);
        }
    }

    @Override
    public void onClose(WebSocket conexion, int codigo, String motivo, boolean remoto) {
        SesionCliente sesion = sesiones.remove(conexion);
        if (sesion != null) {
            sesion.cerrar();
        }
    }

    @Override
    public void onError(WebSocket conexion, Exception error) {
        System.out.println("Error en WebSocket: " + error.getMessage());
    }

    @Override
    public void onStart() {
        System.out.println("Servidor WebSocket escuchando en el puerto " + getPort());
    }

    public static void main(String[] args) {
        // En la nube el puerto llega en la variable PORT; en local usamos 8080.
        String puerto = System.getenv("PORT");
        new ServidorWebSocket(puerto != null ? Integer.parseInt(puerto) : 8080).start();
    }
}