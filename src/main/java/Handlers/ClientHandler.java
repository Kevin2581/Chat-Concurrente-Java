package concurrentChat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

/**
 * Clase: ClientHandler
 * Autor: Kevin del Jesús González Maas
 *
 * Descripción:
 * Esta clase maneja a cada cliente conectado al servidor.
 * Se ejecuta en un hilo independiente por cliente, y se encarga de:
 *  - Recibir los mensajes que el cliente envía.
 *  - Procesar comandos (cambio de nombre, mensaje global o privado).
 *  - Enviar mensajes a otros clientes.
 *
 * Comandos implementados:
 *  - change-userName [nuevoNombre] → cambia el nombre del usuario.
 *  - send-msg [usuarioDestino] [mensaje] → envía mensaje privado.
 *  - global-msg [mensaje] → envía mensaje a todos los usuarios conectados.
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private String userName = "Anonimo";
    private List<ClientHandler> clients;

    public ClientHandler(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
        try {
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("❌ Error al inicializar cliente: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            String mensaje;
            // Escucha constante de mensajes provenientes del cliente
            while ((mensaje = input.readLine()) != null) {

                // Comando: cambio de nombre de usuario
                if (mensaje.startsWith("change-userName")) {
                    String[] partes = mensaje.split(" ", 2);
                    if (partes.length == 2) {
                        String oldName = userName;
                        userName = partes[1];
                        sendToAll("🔁 " + oldName + " ahora se llama " + userName);
                    }
                }

                // Comando: mensaje privado
                else if (mensaje.startsWith("send-msg")) {
                    String[] partes = mensaje.split(" ", 3);
                    if (partes.length == 3) {
                        String targetUser = partes[1];
                        String msg = partes[2];
                        sendPrivateMessage(targetUser, msg);
                    }
                }

                // Comando: mensaje global
                else if (mensaje.startsWith("global-msg")) {
                    String[] partes = mensaje.split(" ", 2);
                    if (partes.length == 2) {
                        sendToAll("🌍 [" + userName + "]: " + partes[1]);
                    }
                }

                // Mensaje común (sin comando)
                else {
                    sendToAll("💬 [" + userName + "]: " + mensaje);
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Cliente desconectado: " + userName);
        } finally {
            try {
                clients.remove(this);
                socket.close();
            } catch (IOException e) {
                System.err.println("Error cerrando socket del cliente.");
            }
        }
    }

    /** Envía un mensaje a todos los clientes conectados */
    private void sendToAll(String mensaje) {
        for (ClientHandler client : clients) {
            client.output.println(mensaje);
        }
    }

    /** Envía un mensaje privado a un usuario específico */
    private void sendPrivateMessage(String targetUser, String mensaje) {
        for (ClientHandler client : clients) {
            if (client.userName.equalsIgnoreCase(targetUser)) {
                client.output.println("📩 (Privado de " + userName + "): " + mensaje);
                this.output.println("📤 (Privado a " + targetUser + "): " + mensaje);
                return;
            }
        }
        this.output.println("⚠️ Usuario no encontrado: " + targetUser);
    }
}
