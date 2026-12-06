package cmab;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class PendingInteractionService {

    private final ConcurrentHashMap<String, PendingInteraction> pending =
            new ConcurrentHashMap<>();

    public void save(
            String sessionId,
            TeachingStrategy strategy,
            LearnerContext context,
            String retrievedKnowledge) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be empty.");
        }

        if (strategy == null || context == null) {
            throw new IllegalArgumentException("Strategy and context are required.");
        }

        LearnerContext contextSnapshot = new LearnerContext(
                context.getProficiencyLevel(),
                context.getAccuracy(),
                context.getInteractionCount(),
                context.getRecentPerformance()
        );

        pending.put(sessionId, new PendingInteraction(
                strategy,
                contextSnapshot,
                retrievedKnowledge
        ));
    }

    public PendingInteraction get(String sessionId) {
        return pending.get(sessionId);
    }

    public void clear(String sessionId) {
        pending.remove(sessionId);
    }

    public static class PendingInteraction {

        private final TeachingStrategy strategy;
        private final LearnerContext context;
        private final String retrievedKnowledge;

        public PendingInteraction(
                TeachingStrategy strategy,
                LearnerContext context,
                String retrievedKnowledge) {

            this.strategy = strategy;
            this.context = context;
            this.retrievedKnowledge = retrievedKnowledge;
        }

        public TeachingStrategy getStrategy() {
            return strategy;
        }

        public LearnerContext getContext() {
            return context;
        }

        public String getRetrievedKnowledge() {
            return retrievedKnowledge;
        }
    }
}
