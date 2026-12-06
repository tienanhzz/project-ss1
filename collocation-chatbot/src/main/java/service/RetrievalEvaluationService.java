
package service;

import dto.Collocation;
import dto.RetrievalResult;
import dto.RetrievalTestCase;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class RetrievalEvaluationService {

    private final SemanticRetrievalService retrievalService;

    public RetrievalEvaluationService(
            SemanticRetrievalService retrievalService) {

        this.retrievalService = retrievalService;
    }

    public void evaluate() {

        // STEP 1: CREATE TEST DATASET
        List<RetrievalTestCase> testCases = new ArrayList<>();

        testCases.add(new RetrievalTestCase(
                "I have to decide what I should do.",
                Set.of("make a decision")
        ));

        testCases.add(new RetrievalTestCase(
                "Let's rest for a few minutes.",
                Set.of("take a break")
        ));

        testCases.add(new RetrievalTestCase(
                "Please focus on what the teacher says.",
                Set.of("pay attention")
        ));

        // STEP 2: INITIALIZE METRICS
        int totalRelevant = 0;
        int totalRetrieved = 0;
        int totalCorrect = 0;

        // STEP 3: EVALUATE EACH QUERY
        for (RetrievalTestCase testCase : testCases) {

            List<RetrievalResult> results =
                    retrievalService.retrieve(
                            testCase.getQuery(), 2
                    );

            Set<String> expected =
                    testCase.getExpectedCollocations();

            int correct = 0;

            for (RetrievalResult result : results) {

                Collocation item = result.getCollocation();

                if (expected.contains(item.getWordCombination())) {
                    correct++;
                }
            }

            totalCorrect += correct;
            totalRetrieved += results.size();
            totalRelevant += expected.size();

            System.out.println("\nQuery: " + testCase.getQuery());
            System.out.println("Expected: " + expected);
            System.out.println("Retrieved:");

            for (RetrievalResult result : results) {
                System.out.println(
                        "- " + result.getCollocation()
                                .getWordCombination()
                                + " | Score: "
                                + result.getSimilarityScore()
                );
            }

            System.out.println("Correct: " + correct);
        }

        // STEP 4: CALCULATE METRICS
        double precision = totalRetrieved == 0
                ? 0
                : (double) totalCorrect / totalRetrieved;

        double recall = totalRelevant == 0
                ? 0
                : (double) totalCorrect / totalRelevant;

        double f1Score = (precision + recall) == 0
                ? 0
                : 2 * precision * recall
                / (precision + recall);

        // STEP 5: PRINT FINAL REPORT
        System.out.println("\n========== RETRIEVAL EVALUATION ==========");

        System.out.println("Total Queries: " + testCases.size());

        System.out.printf("Precision: %.4f%n", precision);
        System.out.printf("Recall: %.4f%n", recall);
        System.out.printf("F1-score: %.4f%n", f1Score);

        System.out.println("==========================================");
    }
}

