import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    // Store all connected clients
    private static Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(5050)) {

            System.out.println("Chat Server Started...");
            System.out.println("Server IP: 10.249.250.39");
            System.out.println("Waiting for clients...\n");

            // Accept multiple clients continuously
            while (true) {

                Socket socket = serverSocket.accept();

                ClientHandler client =
                        new ClientHandler(socket);

                clients.add(client);
                client.start();

                System.out.println(
                    "New client connected! Total users: "
                    + clients.size()
                );
            }

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    // Send a message to all connected clients except sender
    public static void broadcast(String message,
                                 ClientHandler sender) {

        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    // Handle each client separately
    static class ClientHandler extends Thread {

        private Socket socket;
        private BufferedReader input;
        private PrintWriter output;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void sendMessage(String message) {
            synchronized (this) {
                output.println(message);
            }
        }

        public void run() {

            try {
                input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                output = new PrintWriter(
                    socket.getOutputStream(), true
                );

                output.println("Enter your username:");
                username = input.readLine();

                if (username == null || username.trim().isEmpty()) {
                    username = "Guest";
                }

                System.out.println(username + " joined the chat.");

                broadcast(username + " joined the chat!", this);

                String message;

                while ((message = input.readLine()) != null) {

                    if (message.equalsIgnoreCase("/exit")) {
                        break;
                    }

                    System.out.println(username + ": " + message);

                    broadcast(username + ": " + message, this);
                }

            } catch (IOException e) {
                System.out.println("Connection lost.");
            } finally {

                clients.remove(this);

                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }

                if (username != null) {
                    System.out.println(username + " left the chat.");
                    broadcast(username + " left the chat!", this);
                }

                System.out.println(
                    "Remaining users: " + clients.size()
                );
            }
        }
    }
}
