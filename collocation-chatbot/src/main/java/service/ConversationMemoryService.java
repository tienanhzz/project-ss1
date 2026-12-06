
package service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ConversationMemoryService {

    private final ConcurrentHashMap<String, List<String>> conversations =
            new ConcurrentHashMap<>();

    public void addMessage(String sessionId, String message) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be null or empty.");
        }

        conversations.computeIfAbsent(
                sessionId,
                key -> new CopyOnWriteArrayList<>()
        ).add(message);
    }

    public List<String> getHistory(String sessionId) {

        if (sessionId == null || sessionId.isBlank()) {
            return new ArrayList<>();
        }

        List<String> history = conversations.get(sessionId);

        return history == null
                ? new ArrayList<>()
                : new ArrayList<>(history);
    }

    public void clearHistory(String sessionId) {

        if (sessionId != null && !sessionId.isBlank()) {
            conversations.remove(sessionId);
        }
    }
}
