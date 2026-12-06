
package service;

import cmab.LearnerContext;
import cmab.LinUCBSelector;
import cmab.PendingInteractionService;
import cmab.TeachingStrategy;
import dto.FeedbackRequest;
import dto.FeedbackResponse;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class FeedbackService {

    private final PendingInteractionService pendingInteractionService;
    private final LinUCBSelector linUCBSelector;

    public FeedbackService(
            PendingInteractionService pendingInteractionService,
            LinUCBSelector linUCBSelector) {

        this.pendingInteractionService = pendingInteractionService;
        this.linUCBSelector = linUCBSelector;
    }

    public FeedbackResponse evaluateAnswer(FeedbackRequest request) {

        if (request == null
                || request.getSessionId() == null
                || request.getSessionId().isBlank()
                || request.getAnswer() == null
                || request.getAnswer().isBlank()) {

            throw new IllegalArgumentException(
                    "Session ID and answer are required."
            );
        }

        // 1. Retrieve pending interaction
        PendingInteractionService.PendingInteraction interaction =
                pendingInteractionService.get(request.getSessionId());

        if (interaction == null) {
            throw new IllegalStateException(
                    "No pending interaction found for this session."
            );
        }

        // 2. Retrieve selected strategy and learner context
        TeachingStrategy strategy = interaction.getStrategy();

        LearnerContext context = interaction.getContext();

        // 3. Get expected answer from retrieved knowledge
        String correctAnswer = extractCollocation(
                interaction.getRetrievedKnowledge()
        );

        if (correctAnswer == null || correctAnswer.isBlank()) {
            throw new IllegalStateException(
                    "No valid collocation answer found in retrieved knowledge."
            );
        }

        // 4. Normalize learner answer
        String learnerAnswer = normalize(request.getAnswer());

        String expectedAnswer = normalize(correctAnswer);

        // 5. Evaluate answer
        boolean isCorrect = learnerAnswer.equals(expectedAnswer);

        // 6. Calculate reward
        double reward = isCorrect ? 1.0 : 0.0;

        // 7. Update LinUCB model
        linUCBSelector.updateReward(
                strategy,
                context,
                reward
        );

        // 8. Update learner performance
        double newAccuracy = (context.getAccuracy() + reward) / 2.0;

        context.setAccuracy(newAccuracy);
        context.setRecentPerformance(reward);
        context.setInteractionCount(
                context.getInteractionCount() + 1
        );

        // 9. Clear processed interaction
        pendingInteractionService.clear(request.getSessionId());

        // 10. Return feedback
        String feedback;

        if (isCorrect) {
            feedback = "Correct! Well done. You used the correct collocation.";
        } else {
            feedback = "Incorrect. Please review the collocation and try again.";
        }

        return new FeedbackResponse(
                isCorrect,
                reward,
                feedback,
                correctAnswer
        );
    }

    private String extractCollocation(String knowledge) {

        if (knowledge == null || knowledge.isBlank()) {
            return null;
        }

        String marker = "Collocation:";

        int start = knowledge.indexOf(marker);

        if (start == -1) {
            return null;
        }

        start += marker.length();

        int end = knowledge.indexOf("\n", start);

        if (end == -1) {
            end = knowledge.length();
        }

        return knowledge.substring(start, end).trim();
    }

    private String normalize(String text) {
        return text.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }
}
