package cmab;

public interface TeachingStrategySelector {

    TeachingStrategy selectStrategy(LearnerContext context);

    void updateReward(
            TeachingStrategy strategy,
            LearnerContext context,
            double reward
    );
}
