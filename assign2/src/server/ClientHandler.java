package server;

import java.io.*;
import java.net.Socket;
import java.util.List;
import server.OllamaClient;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final BufferedReader in;
    private final BufferedWriter out;
    private final AuthManager authManager;
    private String username;
    private boolean authenticated = false;

    public ClientHandler(Socket socket, AuthManager authManager) throws IOException {
        this.clientSocket = socket;
        this.authManager = authManager;
        this.in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        this.out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
    }

    @Override
    public void run() {
        try {
            out.write("Welcome to the chat server!\n");
            out.flush();

            // Step 1: Try token authentication
            String firstLine = in.readLine();
            if (firstLine != null && !firstLine.isBlank()) {
                if (authManager.isValidToken(firstLine)) {
                    this.username = authManager.getUsernameFromToken(firstLine);
                    this.authenticated = true;
                    out.write("Token authentication successful! Welcome back, " + username + "!\n");
                    out.write("You may start sending messages.\n");
                    out.flush();
                } else {
                    out.write("Invalid or expired token.\n");
                    out.flush();
                }
            }

            // Step 2: Fallback to username/password login
            if (!authenticated) {
                int maxAttempts = 3;
                for (int attempts = 1; attempts <= maxAttempts; attempts++) {
                    out.write("Enter username:\n");
                    out.flush();
                    String user = in.readLine();

                    out.write("Enter password:\n");
                    out.flush();
                    String pass = in.readLine();

                    if (authManager.validateCredentials(user, pass)) {
                        this.username = user;
                        this.authenticated = true;
                        String token = authManager.generateToken(user);

                        out.write("Authentication successful! Your token is: " + token + "\n");
                        out.write("Save this token to reconnect without logging in.\n");
                        out.write("You may start sending messages.\n");
                        out.flush();
                        break;
                    } else {
                        out.write("Invalid credentials. Attempt " + attempts + " of " + maxAttempts + "\n");
                        if (attempts == maxAttempts) {
                            out.write("Too many failed attempts. Connection closed.\n");
                        }
                        out.flush();
                    }
                }
            }

            // Step 3: Messaging loop
            if (!authenticated) {
                return; // Authentication failed; exit
            }

            RoomManager roomManager = RoomManager.getInstance();
            ChatRoom currentRoom = null;

            // Main loop for room selection and chat
            while (true) {
                // Room selection loop
                currentRoom = null;
                while (true) {
                    out.write("\nComandos disponíveis:\n");
                    out.write("LIST - listar salas\n");
                    out.write("JOIN <nome_sala> - entrar ou criar sala\n");
                    out.write("Digite o seu comando:\n");
                    out.flush();

                    String input = in.readLine();
                    if (input == null) {
                        return; // client disconnected
                    }

                    if (input.equalsIgnoreCase("LIST")) {
                        List<String> rooms = roomManager.listRoomNames();
                        if (rooms.isEmpty()) {
                            out.write("Nenhuma sala disponível.\n");
                        } else {
                            out.write("Salas disponíveis:\n");
                            for (String room : rooms) {
                                out.write("- " + room + "\n");
                            }
                        }
                        out.flush();
                    } else if (input.toUpperCase().startsWith("JOIN ")) {
                        String roomName = input.substring(5).trim();
                        if (roomName.isEmpty()) {
                            out.write("Nome da sala inválido.\n");
                            out.flush();
                            continue;
                        }

                        currentRoom = roomManager.getOrCreateRoom(roomName);
                        currentRoom.addUser(username, out);

                        out.write("Entraste na sala: " + roomName + "\n");
                        out.write("Mensagens anteriores:\n");
                        for (String msg : currentRoom.getMessageHistory()) {
                            out.write(msg + "\n");
                        }
                        out.write("Digite '/sair' para sair da sala e voltar ao menu principal.\n");
                        out.flush();

                        break; // exit room selection loop and enter chat loop
                    } else {
                        out.write("Comando inválido.\n");
                        out.flush();
                    }
                }

                // Inside room chat loop
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equalsIgnoreCase("/sair")) {
                        out.write("A sair da sala e a voltar ao menu principal...\n");
                        out.flush();
                        currentRoom.removeUser(username);
                        currentRoom = null;
                        break;  // exit to room selection loop
                    }

                    String formatted = username + ": " + message;
                    currentRoom.broadcast(formatted);

                    if (currentRoom.isAI()) {
                        String botReply;
                        try {
                            botReply = OllamaClient.sendPrompt("llama3", message);
                        } catch (IOException e) {
                            botReply = "Erro ao contactar o modelo AI.";
                        }
                        currentRoom.broadcast("Bot: " + botReply);
                    }
                }

                if (currentRoom != null) {
                    currentRoom.removeUser(username);
                    currentRoom = null;
                }
            }


        } catch (IOException e) {
            System.out.println("Client disconnected: " + clientSocket.getInetAddress());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException ignore) {}
        }
    }
}
