package client;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.Scanner;

public class ChatClient {
    private static final String SERVER = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try (Socket socket = new Socket(SERVER, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            System.out.println(in.readLine()); // "Welcome to the chat server!"

            String username = null;
            boolean usingToken = false;

            // 🔹 Step 1: Ask if user wants to use token
            while (true) {
                System.out.print("Do you want to use a saved token for login? (y/n): ");
                String choice = scanner.nextLine().trim().toLowerCase();

                if (choice.equals("y")) {
                    System.out.print("Username: ");
                    username = scanner.nextLine().trim();

                    Path tokenPath = Paths.get("token_" + username + ".txt");
                    if (Files.exists(tokenPath)) {
                        String token = Files.readString(tokenPath).trim();
                        out.write(token + "\n");
                        out.flush();
                        usingToken = true;
                        break;
                    } else {
                        System.out.println("⚠️ Token file not found for user " + username + ". Try again.");
                    }
                } else if (choice.equals("n")) {
                    out.write("\n"); // Send empty line to skip token
                    out.flush();
                    break;
                } else {
                    System.out.println("Please enter 'y' or 'n'.");
                }
            }

            // 🔹 Step 2: Manual login flow if not using token
            if (!usingToken) {
                System.out.println(in.readLine()); // "Enter username:"
                username = scanner.nextLine();
                out.write(username + "\n");
                out.flush();

                System.out.println(in.readLine()); // "Enter password:"
                String password = scanner.nextLine();
                out.write(password + "\n");
                out.flush();
            }

            // 🔹 Step 3: Read server responses and save token
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println(line);

                if (line.startsWith("Authentication successful! Your token is:")) {
                    String token = line.substring(line.indexOf(":") + 1).trim();
                    if (username != null && !username.isBlank()) {
                        String filename = "token_" + username + ".txt";
                        try {
                            Files.writeString(Paths.get(filename), token);
                            System.out.println("✅ Token saved to: " + filename);
                        } catch (IOException e) {
                            System.out.println("⚠️ Failed to save token: " + e.getMessage());
                        }
                    }
                }

                if (line.contains("You may start sending messages.")) {
                    break;
                }

                if (line.contains("Too many failed attempts") || line.contains("Connection closed")) {
                    return;
                }
            }

            // 🔹 Step 4: Start thread to listen for messages
            Thread readerThread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException ignored) {}
            });
            readerThread.start();

            // 🔹 Step 5: Chat loop
            while (true) {
                String input = scanner.nextLine();
                out.write(input + "\n");
                out.flush();
            }

        } catch (IOException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
    }
}
