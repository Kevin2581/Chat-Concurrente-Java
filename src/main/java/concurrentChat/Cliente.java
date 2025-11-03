package concurrentChat;

import Handlers.WriteHandler;
import Handlers.ReadHandler;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    // --- Variables de Instancia ---
    // Se mueven las variables estáticas a variables de instancia
    private int puertoDestino = 8080;
    private String hostDestino = "localhost";
    private Socket socketConexion = null;

    /**
     * El método main ahora solo sirve como punto de entrada
     * para instanciar y ejecutar el cliente.
     */
    public static void main(String[] args) {
        // Se crea una instancia de Cliente y se llama a su método de inicio
        new Cliente().iniciar();
    }

    /**
     * Método de instancia que contiene la lógica principal del cliente.
     */
    public void iniciar() {
        // Se crea UN solo scanner para la configuración inicial.
        // IMPORTANTE: NO se usa try-with-resources para no cerrar System.in.
        // Si System.in se cierra, WriteHandler no podrá leer el teclado.
        Scanner lectorComandos = new Scanner(System.in);

        System.out.println("Comando: ");
        String comandoInput = lectorComandos.nextLine();

        // Se mantiene la lógica original de "start-conection"
        if (comandoInput.equalsIgnoreCase("start-conection")) {
            this.socketConexion = conectar(lectorComandos);
        } else {
            System.err.println("Comando no válido. Saliendo.");
            return;
        }

        // Si la conexión falló (retornó null), se termina el programa.
        if (this.socketConexion == null) {
            System.err.println("No se pudo establecer la conexión. Saliendo.");
            return;
        }

        System.out.println("--- Conexión exitosa ---");
        System.out.println("Escribe tus mensajes y presiona Enter.");
        System.out.println("Comandos disponibles: /global-msg, /send-msg, /change-username, /exit");

        // --- Iniciar hilos de lectura y escritura ---
        // (Se asume que las clases ReadHandler y WriteHandler existen)
        try {
            // Pasamos el socket a los Handlers
            WriteHandler writer = new WriteHandler(this.socketConexion);
            ReadHandler reader = new ReadHandler(this.socketConexion);

            Thread hiloEscritor = new Thread(writer);
            Thread hiloLector = new Thread(reader);

            hiloEscritor.start();
            hiloLector.start();

            // Esperamos a que el hilo de lectura termine (p.ej., el servidor se cierra o /exit)
            hiloLector.join();
            
            // Una vez que el lector termina, cerramos el escritor y el socket
            // (Esto asume que WriteHandler detectará el socket cerrado y terminará)
            hiloEscritor.interrupt(); // Interrumpir el escritor si está esperando entrada
            this.socketConexion.close();

        } catch (IOException ex) {
            System.err.println("Error en la comunicación: " + ex.getMessage());
        } catch (InterruptedException ex) {
            System.err.println("Hilo de lectura interrumpido.");
        } finally {
             System.out.println("Cliente desconectado.");
        }
    }

    /**
     * Intenta establecer la conexión con el servidor.
     * * @param lectorDatos El Scanner (ya abierto) para leer la IP y el puerto.
     * @return El Socket conectado, o null si la conexión falla.
     */
    private Socket conectar(Scanner lectorDatos) {
        try {
            System.out.print("Introduce la IP del servidor (ej. localhost): ");
            hostDestino = lectorDatos.nextLine().trim();

            System.out.print("Introduce el puerto (ej. 8080): ");
            puertoDestino = Integer.parseInt(lectorDatos.nextLine().trim());

            Socket socket = new Socket(hostDestino, puertoDestino);
            System.out.println("Estableciendo conexión con " + hostDestino + ":" + puertoDestino + "...");
            return socket;

        } catch (IOException ex) {
            System.err.println("Error al conectar: " + ex.getMessage());
            return null;
        } catch (NumberFormatException ex) {
            System.err.println("Error: El puerto debe ser un número.");
            return null;
        } catch (IllegalArgumentException ex) {
             System.err.println("Error: Puerto fuera de rango.");
             return null;
        }
    }
}