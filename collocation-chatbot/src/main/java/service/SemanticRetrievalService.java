
package service;

import dto.Collocation;
import dto.RetrievalResult;
import org.springframework.stereotype.Service;
import repository.CollocationRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SemanticRetrievalService {

    private final CollocationRepository repository;
    private final EmbeddingService embeddingService;

    private final Map<String, List<Float>> knowledgeEmbeddings =
            new HashMap<>();

    private boolean initialized = false;

    // Experimental threshold: to be calibrated later
    private static final double SIMILARITY_THRESHOLD = 0.60;

    public SemanticRetrievalService(
            CollocationRepository repository,
            EmbeddingService embeddingService) {

        this.repository = repository;
        this.embeddingService = embeddingService;
    }

    private synchronized void initializeKnowledgeBase() {

        if (initialized) {
            return;
        }

        for (Collocation item : repository.findAll()) {

            String text = buildKnowledgeText(item);

            List<Float> vector =
                    embeddingService.embedText(text);

            knowledgeEmbeddings.put(
                    item.getWordCombination(),
                    vector
            );
        }

        initialized = true;
    }

    private String buildKnowledgeText(Collocation item) {

        return "Collocation: " + item.getWordCombination()
                + ". Meaning: " + item.getMeaning()
                + ". Example: " + item.getExampleSentence()
                + ". Common mistake: " + item.getCommonMistake();
    }

    private double cosineSimilarity(
            List<Float> vectorA,
            List<Float> vectorB) {

        if (vectorA.size() != vectorB.size()) {
            throw new IllegalArgumentException(
                    "Embedding dimensions do not match"
            );
        }

        double dotProduct = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < vectorA.size(); i++) {

            double a = vectorA.get(i);
            double b = vectorB.get(i);

            dotProduct += a * b;
            normA += a * a;
            normB += b * b;
        }

        if (normA == 0 || normB == 0) {
            return 0;
        }

        return dotProduct /
                (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public List<RetrievalResult> retrieve(
            String query,
            int topK) {

        initializeKnowledgeBase();

        List<Float> queryVector =
                embeddingService.embedText(query);

        List<RetrievalResult> results = new ArrayList<>();

        for (Collocation item : repository.findAll()) {

            List<Float> knowledgeVector =
                    knowledgeEmbeddings.get(
                            item.getWordCombination()
                    );

            double score = cosineSimilarity(
                    queryVector,
                    knowledgeVector
            );

            if (score >= SIMILARITY_THRESHOLD) {

                results.add(
                        new RetrievalResult(item, score)
                );
                System.out.println(
                        "Retrieved: " + item.getWordCombination()
                                + " | Similarity Score: " + score
                );
            }
        }

        results.sort((a, b) ->
                Double.compare(
                        b.getSimilarityScore(),
                        a.getSimilarityScore()
                )
        );

        return results.stream()
                .limit(topK)
                .toList();
    }
}
