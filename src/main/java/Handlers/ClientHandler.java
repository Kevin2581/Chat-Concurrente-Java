package Handlers;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Set;

public class ClientHandler implements Runnable {

    private final Socket socketDelCliente;
    private final Set<ClientHandler> listaClientes;
    private BufferedReader lector;
    private PrintWriter escritor;
    private String nombreDeUsuario = "Anonimo";

    public ClientHandler(Socket clientSocket, Set<ClientHandler> clients) {
        this.socketDelCliente = clientSocket;
        this.listaClientes = clients;
    }

    @Override
    public void run() {
        try {
            // --- Inicialización de I/O con codificación UTF-8 ---
            lector = new BufferedReader(
                    new InputStreamReader(socketDelCliente.getInputStream(), StandardCharsets.UTF_8));
            escritor = new PrintWriter(
                    new OutputStreamWriter(socketDelCliente.getOutputStream(), StandardCharsets.UTF_8), true);

            // --- Proceso de Bienvenida ---
            enviarMensaje("Conexión establecida. Usa /exit para salir.");
            enviarMensaje("Introduce tu nombre de usuario:");

            nombreDeUsuario = lector.readLine();
            if (nombreDeUsuario == null || nombreDeUsuario.trim().isEmpty()) {
                nombreDeUsuario = "Anonimo_" + System.currentTimeMillis() % 1000;
            }
            System.err.println(nombreDeUsuario + " se ha unido al chat.");

            // --- Bucle principal de procesamiento de comandos ---
            String lineaEntrante;
            while ((lineaEntrante = lector.readLine()) != null) {
                if (lineaEntrante.equalsIgnoreCase("/exit")) {
                    break;
                }
                procesarComando(lineaEntrante);
            }

        } catch (IOException ex) {
            System.err.println("Conexión perdida con " + nombreDeUsuario + ": " + ex.getMessage());
        } finally {
            // --- Limpieza de recursos ---
            try {
                socketDelCliente.close();
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                // Se remueve al cliente de la lista y se notifica en consola
                listaClientes.remove(this);
                System.err.println(nombreDeUsuario + " se ha desconectado.");
                // Opcional: Notificar a todos que el usuario se fue
                // broadcast("[Sistema]: " + nombreDeUsuario + " ha abandonado el chat.", true);
            }
        }
    }

    /**
     * Método central que parsea la entrada del usuario y delega al método
     * correspondiente.
     * * @param lineaEntrante El comando completo escrito por el usuario.
     */
    private void procesarComando(String lineaEntrante) {
        String[] partes = lineaEntrante.trim().split(" ", 2);
        String comando = partes[0].toLowerCase();
        String argumentos = (partes.length > 1) ? partes[1] : "";

        switch (comando) {
            case "/change-username":
                procesarCambioNombre(argumentos);
                break;
            case "/send-msg":
                procesarMensajePrivado(argumentos);
                break;
            case "/global-msg":
                procesarMensajeGlobal(argumentos);
                break;
            default:
                enviarMensaje("Comando no reconocido: " + comando);
        }
    }

    /**
     * Cambia el nombre de usuario.
     * * @param nuevoNombre Los argumentos del comando (el nuevo nombre).
     */
    private void procesarCambioNombre(String nuevoNombre) {
        if (nuevoNombre.isEmpty()) {
            enviarMensaje("Uso: /change-userName nuevoNombre");
            return;
        }

        String nombrePrevio = nombreDeUsuario;
        nombreDeUsuario = nuevoNombre;
        enviarMensaje("Tu nombre de usuario ahora es: " + nombreDeUsuario);

        // Notifica a todos los demás usando el helper 'broadcast'
        broadcast(nombrePrevio + " ahora se llama " + nombreDeUsuario, true);
    }

    /**
     * Envía un mensaje privado a un usuario específico.
     * * @param argumentos Los argumentos (usuario + mensaje).
     */
    private void procesarMensajePrivado(String argumentos) {
        String[] partes = argumentos.split(" ", 2);
        if (partes.length < 2) {
            enviarMensaje("Uso: /send-msg usuario mensaje");
            return;
        }

        String nombreDestino = partes[0];
        String mensaje = partes[1];

        // Misma lógica de búsqueda con Optional
        Optional<ClientHandler> receptor = listaClientes.stream()
                .filter(cliente -> cliente.nombreDeUsuario.equalsIgnoreCase(nombreDestino))
                .findFirst();

        if (receptor.isPresent()) {
            receptor.get().enviarMensaje("[Privado de " + nombreDeUsuario + "]: " + mensaje);
        } else {
            enviarMensaje("Usuario " + nombreDestino + " no está en línea o no existe.");
        }
    }

    /**
     * Envía un mensaje a todos los demás usuarios.
     * * @param mensaje El mensaje a enviar.
     */
    private void procesarMensajeGlobal(String mensaje) {
        if (mensaje.isEmpty()) {
            enviarMensaje("Uso: /global-msg mensaje");
            return;
        }

        String mensajeFormateado = "[Global de " + nombreDeUsuario + "]: " + mensaje;

        // Refactorizado para usar el helper 'broadcast' y contar los recibidores
        long conteo = listaClientes.stream()
                .filter(cliente -> cliente != this)
                .peek(cliente -> cliente.enviarMensaje(mensajeFormateado))
                .count();

        enviarMensaje("Mensaje global enviado a " + conteo + " usuarios.");
    }

    // --- MÉTODOS HELPER ---

    /**
     * Envía un mensaje (String) a este cliente.
     * * @param mensaje El texto a enviar.
     */
    private void enviarMensaje(String mensaje) {
        if (escritor != null) {
            escritor.println(mensaje);
        }
    }

    /**
     * Envía un mensaje a múltiples clientes en la lista.
     * * @param mensaje   El texto a enviar.
     * @param excluirse Si es true, no se envía el mensaje a este mismo cliente.
     */
    private void broadcast(String mensaje, boolean excluirse) {
        listaClientes.stream()
                .filter(cliente -> !excluirse || cliente != this)
                .forEach(cliente -> cliente.enviarMensaje(mensaje));
    }
}