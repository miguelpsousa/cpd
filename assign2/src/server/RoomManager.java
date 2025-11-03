package server;

import java.util.*;
import java.util.concurrent.locks.*;

public class RoomManager {
    private static final RoomManager instance = new RoomManager();

    private final Map<String, ChatRoom> rooms = new HashMap<>();
    private final Lock lock = new ReentrantLock();

    private RoomManager() {}

    public static RoomManager getInstance() {
        return instance;
    }

    public ChatRoom getOrCreateRoom(String name) {
        lock.lock();
        try {
            return rooms.computeIfAbsent(name, ChatRoom::new);
        } finally {
            lock.unlock();
        }
    }

    public List<String> listRoomNames() {
        lock.lock();
        try {
            return new ArrayList<>(rooms.keySet());
        } finally {
            lock.unlock();
        }
    }
}
