# Servidor de chat en tiempo real (PSP, Reto 05)

Servidor Java 17 (Maven, sin Spring Boot) con dos transportes que comparten la misma lógica:
TCP (`ServidorChat`, un hilo por cliente) y WebSocket (`ServidorWebSocket`).

## Requisitos
Java 17 o superior y Maven. MongoDB (Atlas) es opcional: sin él, el historial se guarda en memoria.

## Compilar y probar
    mvn test

## Arrancar el servidor WebSocket
Desde la carpeta `chat/`:

    mvn compile dependency:copy-dependencies
    java -cp "target/classes:target/dependency/*" es.udit.chat.ServidorWebSocket

En Windows, usa `;` en lugar de `:` dentro de `-cp`.

Puerto: variable `PORT` (8080 por defecto).
Para usar MongoDB, copia `.env.example` a `.env` y escribe tu `MONGODB_URI`. **No subas `.env`.**

## Probar con varios clientes
Abre `prueba-websocket.html` en dos pestañas, pon un nombre distinto en cada una,
pulsa **Conectar** y envía mensajes.

Con TCP (puerto 8082): arranca `es.udit.chat.ServidorChat` y, en otras terminales,
`es.udit.chat.ClienteConsola ana` y `es.udit.chat.ClienteConsola luis`.

## Protocolo (un objeto JSON por mensaje)
| Sentido | Evento | Campos |
|---|---|---|
| Cliente → servidor | `UNIRSE` | `conversacionId`, `usuarioId` |
| Cliente → servidor | `ENVIAR` | `conversacionId`, `texto` (1 a 1000 caracteres) |
| Servidor → cliente | `HISTORIAL` | `conversacionId`, `mensajes` (últimos 50) |
| Servidor → cliente | `MENSAJE` | `mensaje`: `id`, `conversacionId`, `emisorId`, `texto`, `enviadoEn` |
| Servidor → cliente | `ERROR` | `codigo` (`FORMATO_INVALIDO`, `MENSAJE_INVALIDO`, `NO_PARTICIPANTE`), `mensaje` |

## Clases
| Clase | Responsabilidad |
|---|---|
| `ServidorChat`, `ManejadorConexion` | Transporte TCP |
| `ServidorWebSocket` | Transporte WebSocket |
| `SesionCliente` | Lógica de un cliente conectado |
| `Protocolo` | Validación y conversión JSON |
| `GestorConversaciones` | Participantes y reparto de mensajes |
| `RepositorioMensajes` | Persistencia (memoria o MongoDB) |

## Concurrencia
`ConcurrentHashMap` para las conversaciones, `enviar` sincronizado por cliente y UUID como id de mensaje.

## Limitaciones conocidas
No hay autenticación. Con publicaciones simultáneas, dos clientes pueden recibir los mensajes en distinto orden.
