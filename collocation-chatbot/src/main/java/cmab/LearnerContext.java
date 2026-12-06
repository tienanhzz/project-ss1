
package cmab;

public class LearnerContext {

    private String proficiencyLevel;
    private double accuracy;
    private int interactionCount;
    private double recentPerformance;

    public LearnerContext() {
    }

    public LearnerContext(
            String proficiencyLevel,
            double accuracy,
            int interactionCount,
            double recentPerformance) {

        this.proficiencyLevel = proficiencyLevel;
        this.accuracy = accuracy;
        this.interactionCount = interactionCount;
        this.recentPerformance = recentPerformance;
    }

    public String getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(String proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    public int getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(int interactionCount) {
        this.interactionCount = interactionCount;
    }

    public double getRecentPerformance() {
        return recentPerformance;
    }

    public void setRecentPerformance(double recentPerformance) {
        this.recentPerformance = recentPerformance;
    }
}
