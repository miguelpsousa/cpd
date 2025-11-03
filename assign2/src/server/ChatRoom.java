package server;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.locks.*;

public class ChatRoom {
    private final String name;
    private final List<String> messageHistory = new ArrayList<>();
    private final Map<String, BufferedWriter> users = new HashMap<>();

    private final Lock lock = new ReentrantLock();

    public ChatRoom(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addUser(String username, BufferedWriter out) {
        lock.lock();
        try {
            users.put(username, out);
            // Send message history to the new user
            for (String msg : messageHistory) {
                try {
                    out.write(msg + "\n");
                    out.flush();
                } catch (IOException e) {
                    System.out.println("Erro ao enviar histórico para " + username);
                }
            }
            broadcast("** " + username + " entrou na sala " + name + " **");
        } finally {
            lock.unlock();
        }
    }

    public void removeUser(String username) {
        lock.lock();
        try {
            users.remove(username);
            broadcast("** " + username + " saiu da sala " + name + " **");
        } finally {
            lock.unlock();
        }
    }

    public List<String> getMessageHistory() {
        lock.lock();
        try {
            return new ArrayList<>(messageHistory);
        } finally {
            lock.unlock();
        }
    }

    public void broadcast(String message) {
        lock.lock();
        try {
            messageHistory.add(message);
            Iterator<Map.Entry<String, BufferedWriter>> it = users.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, BufferedWriter> entry = it.next();
                BufferedWriter client = entry.getValue();
                try {
                    client.write(message + "\n");
                    client.flush();
                } catch (IOException e) {
                    System.out.println("Removendo cliente " + entry.getKey() + " devido a erro na escrita.");
                    it.remove(); // remove client if cannot write
                }
            }
        } finally {
            lock.unlock();
        }
    }

    public boolean isEmpty() {
        lock.lock();
        try {
            return users.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    public boolean isAI() {
        return name.toLowerCase().startsWith("ai-");
    }

}
