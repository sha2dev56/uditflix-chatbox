package es.udit.chat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SesionClienteTest {

    @Test
    void alUnirseYEnviarRecibeElMensaje() {
        List<String> recibidos = new ArrayList<>();
        SesionCliente sesion = new SesionCliente(new GestorConversaciones(), recibidos::add);

        sesion.procesar("{\"evento\":\"UNIRSE\",\"conversacionId\":\"con-general\",\"usuarioId\":\"ana\"}");
        sesion.procesar("{\"evento\":\"ENVIAR\",\"conversacionId\":\"con-general\",\"texto\":\"Hola\"}");

        assertEquals(1, recibidos.size());
        assertTrue(recibidos.get(0).contains("MENSAJE"));
        assertTrue(recibidos.get(0).contains("Hola"));
    }

    @Test
    void sinUnirseDaNoParticipante() {
        List<String> recibidos = new ArrayList<>();
        SesionCliente sesion = new SesionCliente(new GestorConversaciones(), recibidos::add);

        sesion.procesar("{\"evento\":\"ENVIAR\",\"conversacionId\":\"con-general\",\"texto\":\"Hola\"}");

        assertEquals(1, recibidos.size());
        assertTrue(recibidos.get(0).contains("NO_PARTICIPANTE"));
    }

    @Test
    void unEventoDesconocidoDaFormatoInvalido() {
        List<String> recibidos = new ArrayList<>();
        SesionCliente sesion = new SesionCliente(new GestorConversaciones(), recibidos::add);

        sesion.procesar("{\"evento\":\"BAILAR\"}");

        assertEquals(1, recibidos.size());
        assertTrue(recibidos.get(0).contains("FORMATO_INVALIDO"));
    }
}