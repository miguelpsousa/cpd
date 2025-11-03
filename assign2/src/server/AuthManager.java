package server;

import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AuthManager {
    private final Map<String, String> userCredentials = new HashMap<>();
    private final Map<String, TokenInfo> activeTokens = new ConcurrentHashMap<>();

    private static final Duration TOKEN_VALIDITY_DURATION = Duration.ofMinutes(60);


    public AuthManager(String userFilePath) throws IOException {
        loadUsers(userFilePath);
    }

    private void loadUsers(String filePath) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filePath));
        for (String line : lines) {
            String[] parts = line.split(":", 2);
            if (parts.length == 2) {
                userCredentials.put(parts[0].trim(), parts[1].trim());
            }
        }
    }

    public boolean validateCredentials(String username, String password) {
        return userCredentials.containsKey(username)
                && userCredentials.get(username).equals(password);
    }

    public String generateToken(String username) {
        // ✅ Remove all existing tokens for this user before issuing a new one
        activeTokens.entrySet().removeIf(entry -> entry.getValue().username.equals(username));

        String token = UUID.randomUUID().toString();
        activeTokens.put(token, new TokenInfo(username, Instant.now()));
        return token;
    }

    public boolean isValidToken(String token) {
        if (!activeTokens.containsKey(token)) {
            return false;
        }

        TokenInfo info = activeTokens.get(token);
        Instant now = Instant.now();
        Duration tokenAge = Duration.between(info.createdAt, now);

        return tokenAge.compareTo(TOKEN_VALIDITY_DURATION) <= 0;
    }

    public String getUsernameFromToken(String token) {
        TokenInfo info = activeTokens.get(token);
        return info != null ? info.username : null;
    }

    // Internal class to store token metadata
    private static class TokenInfo {
        String username;
        Instant createdAt;

        TokenInfo(String username, Instant createdAt) {
            this.username = username;
            this.createdAt = createdAt;
        }
    }
}
