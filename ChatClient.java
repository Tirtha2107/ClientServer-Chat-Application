import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("10.249.250.39", 5000);

            System.out.println("Connected to Chat Server!");

            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                socket.getOutputStream(), true
            );

            Scanner sc = new Scanner(System.in);

            // Enter username
            System.out.println(input.readLine());
            String username = sc.nextLine();
            output.println(username);

            System.out.println("Welcome, " + username + "!");
            System.out.println("Type /exit to leave the chat.\n");

            // Receive messages from other users
            Thread receiveThread = new Thread(() -> {
                try {
                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println("\n" + message);
                        System.out.print("You: ");
                    }

                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            });

            receiveThread.setDaemon(true);
            receiveThread.start();

            // Send messages
            while (!socket.isClosed()) {

                System.out.print("You: ");

                String message = sc.nextLine();

                if (message.equalsIgnoreCase("/exit")) {
                    output.println("/exit");
                    break;
                }

                output.println(message);
            }

            socket.close();
            System.out.println("Chat ended.");

        } catch (IOException e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }
}