package es.udit.chat;

/** Cualquier cliente al que se le puede enviar un texto. */
public interface CanalCliente {
    void enviar(String json);
}