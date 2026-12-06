package service;

import cmab.LearnerContext;
import cmab.LinUCBSelector;
import cmab.PendingInteractionService;
import cmab.TeachingStrategy;
import dto.Collocation;
import dto.RetrievalResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final GeminiService geminiService;
    private final SemanticRetrievalService semanticRetrievalService;
    private final ConversationMemoryService memoryService;
    private final LinUCBSelector linUCBSelector;
    private final PendingInteractionService pendingInteractionService;

    public ChatService(
            GeminiService geminiService,
            SemanticRetrievalService semanticRetrievalService,
            ConversationMemoryService memoryService,
            LinUCBSelector linUCBSelector,
            PendingInteractionService pendingInteractionService) {

        this.geminiService = geminiService;
        this.semanticRetrievalService = semanticRetrievalService;
        this.memoryService = memoryService;
        this.linUCBSelector = linUCBSelector;
        this.pendingInteractionService = pendingInteractionService;
    }

    public String generateResponse(String sessionId, String message) {

        // 1. Retrieve conversation history
        List<String> history = memoryService.getHistory(sessionId);

        String conversationHistory = String.join("\n", history);

        // 2. Build contextual query
        String contextualQuery = message;

        if (!history.isEmpty()) {
            contextualQuery = contextualizeQuery(message, history);
        }

        System.out.println("Contextual Query: " + contextualQuery);

        // 3. Build learner context
        LearnerContext learnerContext = new LearnerContext(
                "UNKNOWN",
                0.5,
                history.size() / 2,
                0.5
        );

        // 4. Select teaching strategy using LinUCB
        TeachingStrategy selectedStrategy =
                linUCBSelector.selectStrategy(learnerContext);

        System.out.println(
                "Selected Teaching Strategy: " + selectedStrategy
        );

        // 5. Retrieve relevant collocation knowledge
        int topK = history.isEmpty() ? 2 : 1;

        List<RetrievalResult> relevantData =
                semanticRetrievalService.retrieve(contextualQuery, topK);

        // 6. Build retrieved knowledge
        String knowledge = relevantData.stream()
                .map(result -> {
                    Collocation item = result.getCollocation();

                    return "Collocation: "
                            + item.getWordCombination()
                            + "\nMeaning: "
                            + item.getMeaning()
                            + "\nDefinition: "
                            + item.getDefinition()
                            + "\nExample: "
                            + item.getExampleSentence()
                            + "\nCommon mistake: "
                            + item.getCommonMistake();
                })
                .collect(Collectors.joining("\n\n"));

        // 7. Define instructions based on selected strategy
        String strategyInstructions;

        switch (selectedStrategy) {

            case EXPLANATION:
                strategyInstructions = """
                        Teaching strategy: EXPLANATION

                        Instructions:
                        - Explain the meaning of the target collocation.
                        - Describe its usage and grammatical pattern.
                        - Explain common mistakes made by learners.
                        - Provide a clear example sentence.
                        - Give one short practice question.
                        """;
                break;

            case CONTEXTUAL_EXAMPLES:
                strategyInstructions = """
                        Teaching strategy: CONTEXTUAL_EXAMPLES

                        Instructions:
                        - Provide at least two natural academic example sentences.
                        - Explain the context in which each collocation is used.
                        - Highlight differences in usage where appropriate.
                        - Explain the meaning in Vietnamese.
                        - Give one short practice question.
                        """;
                break;

            case GUIDED_PRACTICE:
                strategyInstructions = """
                        Teaching strategy: GUIDED_PRACTICE

                        Instructions:
                        - Create a short guided collocation exercise.
                        - Give the learner hints to help solve the exercise.
                        - Do not immediately reveal the correct answer.
                        - Encourage the learner to think about the context.
                        - Explain the relevant collocation pattern.
                        """;
                break;

            case ACTIVE_PRACTICE:
                strategyInstructions = """
                        Teaching strategy: ACTIVE_PRACTICE

                        Instructions:
                        - Ask the learner to create an original sentence
                          using the target collocation.
                        - Encourage independent production.
                        - Do not immediately provide the answer.
                        - Explain that the learner will receive corrective feedback.
                        """;
                break;

            default:
                strategyInstructions = """
                        Teaching strategy: EXPLANATION

                        Explain the target collocation clearly
                        and provide one short practice question.
                        """;
                break;
        }

        // 8. Build Gemini prompt
        String prompt = """
                You are an English vocabulary tutor
                specializing in L2 academic collocation learning.

                Previous conversation:
                %s

                Retrieved knowledge:
                %s

                Student's latest message:
                %s

                Selected teaching strategy:
                %s

                Strategy-specific instructions:
                %s

                General instructions:
                1. Use conversation history to understand context.
                2. Identify collocation errors.
                3. Explain why an expression is incorrect.
                4. Suggest the correct collocation when supported
                   by retrieved knowledge.
                5. Give natural academic example sentences.
                6. Explain the meaning in Vietnamese.
                7. Follow the selected teaching strategy.

                Important requirements:
                - Use retrieved knowledge as your primary source.
                - Use conversation history as contextual information.
                - Do not invent collocation entries.
                - Do not assume previous answers are always correct.
                - If no retrieved entry is relevant, explain this limitation.
                - Do not claim that an unsupported expression
                  exists in the retrieved corpus.
                - Keep explanations clear and suitable for L2 learners.

                Be friendly, clear, and educational.
                """.formatted(
                conversationHistory,
                knowledge,
                message,
                selectedStrategy,
                strategyInstructions
        );

        // 9. Generate response using Gemini
        String reply = geminiService.generateResponse(prompt);

        // 10. Save pending interaction for future reward update
        pendingInteractionService.save(
                sessionId,
                selectedStrategy,
                learnerContext,
                knowledge
        );

        // 11. Update conversation memory
        memoryService.addMessage(
                sessionId,
                "Student: " + message
        );

        memoryService.addMessage(
                sessionId,
                "Tutor: " + reply
        );

        return reply;
    }

    // Contextual query rewriting
    private String contextualizeQuery(
            String message,
            List<String> history) {

        String historyText = String.join("\n", history);

        String prompt = """
                You are a query rewriting assistant
                for an English collocation learning chatbot.

                Conversation history:
                %s

                Student's latest message:
                %s

                Task:
                Rewrite the latest message into a standalone
                query for semantic retrieval.

                Important rules:
                1. Identify the main collocation discussed
                   in the previous conversation.
                2. If the latest message is a follow-up question,
                   preserve the previously discussed collocation.
                3. Do not replace the previous collocation
                   with a different collocation.
                4. For requests such as "another example",
                   "give me an example", or "what does it mean",
                   keep the same collocation as the main topic.
                5. Only change the topic if the student explicitly
                   introduces a new collocation.
                6. Return only one standalone retrieval query.
                7. Do not answer the student's question.
                """.formatted(historyText, message);

        return geminiService.generateResponse(prompt).trim();
    }
}
