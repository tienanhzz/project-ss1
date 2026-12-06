package cmab;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

@Component
public class LinUCBSelector implements TeachingStrategySelector {

    private static final int DIMENSION = 4;
    private static final double ALPHA = 1.0;

    private final Map<TeachingStrategy, double[][]> A =
            new EnumMap<>(TeachingStrategy.class);

    private final Map<TeachingStrategy, double[]> b =
            new EnumMap<>(TeachingStrategy.class);

    private final Random random = new Random();

    public LinUCBSelector() {

        for (TeachingStrategy strategy : TeachingStrategy.values()) {

            double[][] matrix = new double[DIMENSION][DIMENSION];

            for (int i = 0; i < DIMENSION; i++) {
                matrix[i][i] = 1.0;
            }

            A.put(strategy, matrix);
            b.put(strategy, new double[DIMENSION]);
        }
    }
    @Override
    public synchronized TeachingStrategy selectStrategy(LearnerContext context) {

        double[] x = convertContext(context);

        Map<TeachingStrategy, Double> scores =
                new EnumMap<>(TeachingStrategy.class);

        double bestScore = Double.NEGATIVE_INFINITY;

        // Calculate LinUCB score for each strategy
        for (TeachingStrategy strategy : TeachingStrategy.values()) {

            double[][] matrix = A.get(strategy);
            double[] vector = b.get(strategy);

            double[][] inverseMatrix = inverse(matrix);

            double[] theta = multiply(inverseMatrix, vector);

            double estimatedReward = dotProduct(theta, x);

            double uncertainty = Math.sqrt(Math.max(
                    0,
                    dotProduct(x, multiply(inverseMatrix, x))
            ));

            double score = estimatedReward + ALPHA * uncertainty;

            scores.put(strategy, score);

            if (score > bestScore) {
                bestScore = score;
            }
        }

        // Collect strategies with equal best scores
        java.util.List<TeachingStrategy> candidates =
                new java.util.ArrayList<>();

        for (Map.Entry<TeachingStrategy, Double> entry
                : scores.entrySet()) {

            if (Math.abs(entry.getValue() - bestScore) < 1e-9) {
                candidates.add(entry.getKey());
            }
        }

        // Randomly select among tied strategies
        return candidates.get(random.nextInt(candidates.size()));
    }

    @Override
    public synchronized void updateReward(
            TeachingStrategy strategy,
            LearnerContext context,
            double reward) {

        if (strategy == null || context == null) {
            throw new IllegalArgumentException(
                    "Strategy and context cannot be null."
            );
        }

        if (!Double.isFinite(reward) || reward < 0 || reward > 1) {
            throw new IllegalArgumentException(
                    "Reward must be between 0 and 1."
            );
        }

        double[] x = convertContext(context);

        double[][] matrix = A.get(strategy);
        double[] vector = b.get(strategy);

        for (int i = 0; i < DIMENSION; i++) {

            vector[i] += reward * x[i];

            for (int j = 0; j < DIMENSION; j++) {
                matrix[i][j] += x[i] * x[j];
            }
        }
    }

    private double[] convertContext(LearnerContext context) {

        if (context == null) {
            throw new IllegalArgumentException(
                    "Learner context cannot be null."
            );
        }

        double proficiency = switch (
                context.getProficiencyLevel() == null
                        ? ""
                        : context.getProficiencyLevel().toUpperCase()
                ) {
            case "A1" -> 0.2;
            case "A2" -> 0.4;
            case "B1" -> 0.6;
            case "B2" -> 0.8;
            case "C1", "C2" -> 1.0;
            default -> 0.5;
        };

        double accuracy = context.getAccuracy();
        double interactions = Math.min(
                context.getInteractionCount() / 20.0,
                1.0
        );
        double performance = context.getRecentPerformance();

        if (!Double.isFinite(accuracy)
                || !Double.isFinite(performance)
                || accuracy < 0 || accuracy > 1
                || performance < 0 || performance > 1
                || context.getInteractionCount() < 0) {

            throw new IllegalArgumentException(
                    "Invalid learner context values."
            );
        }

        return new double[]{
                proficiency,
                accuracy,
                interactions,
                performance
        };
    }

    private double dotProduct(double[] a, double[] b) {

        double result = 0;

        for (int i = 0; i < a.length; i++) {
            result += a[i] * b[i];
        }

        return result;
    }

    private double[] multiply(double[][] matrix, double[] vector) {

        double[] result = new double[DIMENSION];

        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                result[i] += matrix[i][j] * vector[j];
            }
        }

        return result;
    }

    private double[][] inverse(double[][] matrix) {

        int n = DIMENSION;
        double[][] augmented = new double[n][2 * n];

        for (int i = 0; i < n; i++) {
            System.arraycopy(matrix[i], 0, augmented[i], 0, n);
            augmented[i][i + n] = 1.0;
        }

        for (int i = 0; i < n; i++) {

            double pivot = augmented[i][i];

            if (Math.abs(pivot) < 1e-10) {
                throw new IllegalStateException(
                        "Matrix is singular."
                );
            }

            for (int j = 0; j < 2 * n; j++) {
                augmented[i][j] /= pivot;
            }

            for (int k = 0; k < n; k++) {

                if (k == i) {
                    continue;
                }

                double factor = augmented[k][i];

                for (int j = 0; j < 2 * n; j++) {
                    augmented[k][j] -=
                            factor * augmented[i][j];
                }
            }
        }

        double[][] result = new double[n][n];

        for (int i = 0; i < n; i++) {
            System.arraycopy(
                    augmented[i],
                    n,
                    result[i],
                    0,
                    n
            );
        }

        return result;
    }
}
