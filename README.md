# 💻 Chat Concurrente en Java

Este es un proyecto de un sistema de chat cliente-servidor implementado en Java. Utiliza Sockets para la comunicación en red y concurrencia (hilos) para permitir que múltiples clientes se conecten y comuniquen simultáneamente.

## 🚀 Características

* **Servidor Concurrente:** Capaz de manejar múltiples clientes al mismo tiempo sin que uno bloquee a otro, gracias al uso de `Threads`.
* **Mensajería Global:** Los usuarios pueden enviar mensajes que son transmitidos a todos los demás clientes conectados.
* **Mensajería Privada:** Permite a un usuario enviar un mensaje directo a otro usuario específico.
* **Cambio de Nombre de Usuario:** Los usuarios pueden cambiar su nombre de usuario en cualquier momento (por defecto inician como "Anonimo").
* **Manejo de Conexiones:** El servidor detecta cuando un cliente se conecta y se desconecta.

## 🛠️ Arquitectura del Proyecto

El proyecto está compuesto por tres clases principales:

1.  **`Servidor.java`**
    * Es el punto de entrada principal del servidor.
    * Abre un `ServerSocket` en un puerto específico (por defecto `8080`).
    * Entra en un bucle infinito para aceptar conexiones de clientes (`Socket`).
    * Por cada cliente que se conecta, crea e inicia un nuevo hilo (`Thread`) utilizando la clase `ClientHandler`.
    * Mantiene una lista compartida de todos los `ClientHandler` conectados.

2.  **`ClientHandler.java`**
    * Implementa `Runnable` y se ejecuta en un hilo separado por cada cliente.
    * Es responsable de toda la lógica de comunicación de un cliente específico.
    * Escucha constantemente los mensajes entrantes de su cliente.
    * Procesa los comandos (`change-userName`, `send-msg`, `global-msg`) y distribuye los mensajes al cliente o clientes correspondientes.

3.  **`Cliente.java`**
    * Es la aplicación que ejecuta el usuario final.
    * Se conecta al servidor pidiendo al usuario una IP y un puerto.
    * Inicia un hilo dedicado (`Thread`) únicamente para escuchar y mostrar los mensajes que llegan desde el servidor.
    * El hilo principal se queda en un bucle para leer la entrada del usuario (`Scanner`) y enviarla al servidor.

## 📜 Comandos Disponibles

Una vez conectado, puedes usar los siguientes comandos:

* **Cambiar nombre de usuario:**
    ```
    change-userName [nuevoNombre]
    ```
    *Ejemplo: `change-userName Maria`*

* **Enviar mensaje privado:**
    ```
    send-msg [usuarioDestino] [mensaje]
    ```
    *Ejemplo: `send-msg Pedro Hola, ¿cómo estás?`*

* **Enviar mensaje global (alternativa):**
    ```
    global-msg [mensaje]
    ```
    *Ejemplo: `global-msg Hola a todos`*

* **Mensaje global (por defecto):**
    Si escribes cualquier texto que no comience con un comando reconocido, se enviará automáticamente como un mensaje global.

## 👤 Autor

* **Kevin del Jesús González Maas**
