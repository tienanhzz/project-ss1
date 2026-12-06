
package dto;

public class RetrievalResult {

    private final Collocation collocation;
    private final double similarityScore;

    public RetrievalResult(
            Collocation collocation,
            double similarityScore) {

        this.collocation = collocation;
        this.similarityScore = similarityScore;
    }

    public Collocation getCollocation() {
        return collocation;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }
}
