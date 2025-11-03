/*
 * ============================================================================
 *  Archivo: Servidor.java
 *  Autor: Kevin del Jesús González Maas
 *  Descripción:
 *      Servidor concurrente para el chat.
 *      Permite que varios clientes se conecten simultáneamente.
 *      Cada cliente se maneja en un hilo independiente mediante ClientHandler.
 * ============================================================================
 */

package concurrentChat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase principal del servidor del chat concurrente.
 * 
 * Este servidor:
 *  - Espera conexiones entrantes en un puerto definido (por defecto 8080).
 *  - Por cada cliente nuevo, crea un hilo usando la clase ClientHandler.
 *  - Maneja múltiples usuarios al mismo tiempo.
 */
public class Servidor {

    // Puerto en el que escuchará el servidor
    private static final int PORT = 8080;

    // Lista compartida de clientes conectados
    private static final List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("💻 Servidor de chat concurrente iniciado...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✅ Servidor activo en localhost:" + PORT);

            // Ciclo infinito para aceptar múltiples clientes
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("🟢 Nuevo cliente conectado: " + socket.getInetAddress());

                // Crear un nuevo manejador de cliente
                ClientHandler clientHandler = new ClientHandler(socket, clients);

                // Agregar a la lista de clientes conectados
                synchronized (clients) {
                    clients.add(clientHandler);
                }

                // Crear un hilo por cada cliente conectado
                Thread clientThread = new Thread(clientHandler);
                clientThread.start();
            }

        } catch (IOException e) {
            System.err.println("❌ Error al iniciar el servidor: " + e.getMessage());
        }
    }
}
