package concurrentChat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Clase: Cliente
 * Autor: Kevin del Jesús González Maas
 *
 * Descripción:
 * Este archivo representa al cliente que se conecta al servidor.
 * Permite enviar mensajes (globales o privados) y cambiar el nombre de usuario.
 * Escucha constantemente los mensajes que llegan desde el servidor.
 *
 * Comandos disponibles:
 *  - change-userName [nuevoNombre]
 *  - send-msg [usuarioDestino] [mensaje]
 *  - global-msg [mensaje]
 *
 * Ejemplo de ejecución:
 *  java concurrentChat.Cliente
 */
public class Cliente {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("🌐 Ingresa la dirección del servidor (ejemplo: localhost): ");
            String servidor = scanner.nextLine();

            System.out.print("🔢 Ingresa el puerto (ejemplo: 5000): ");
            int puerto = Integer.parseInt(scanner.nextLine());

            Socket socket = new Socket(servidor, puerto);
            System.out.println("✅ Conectado al servidor en " + servidor + ":" + puerto);

            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter output = new PrintWriter(socket.getOutputStream(), true);

            // Hilo para escuchar los mensajes del servidor
            Thread recibir = new Thread(() -> {
                try {
                    String mensaje;
                    while ((mensaje = input.readLine()) != null) {
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    System.out.println("❌ Conexión cerrada por el servidor.");
                }
            });
            recibir.start();

            // Bucle para enviar mensajes al servidor
            System.out.println("\n📜 Comandos disponibles:");
            System.out.println("   change-userName [nuevoNombre]");
            System.out.println("   send-msg [usuarioDestino] [mensaje]");
            System.out.println("   global-msg [mensaje]");
            System.out.println("   Escribe tu mensaje directamente para hablar en global.\n");

            while (true) {
                String mensaje = scanner.nextLine();
                output.println(mensaje);
            }
        } catch (IOException e) {
            System.err.println("❌ Error al conectar con el servidor: " + e.getMessage());
        }
    }
}
