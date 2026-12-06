package dto;

public class FeedbackResponse {

    private boolean correct;
    private double reward;
    private String feedback;
    private String correctAnswer;

    public FeedbackResponse() {
    }

    public FeedbackResponse(
            boolean correct,
            double reward,
            String feedback,
            String correctAnswer) {

        this.correct = correct;
        this.reward = reward;
        this.feedback = feedback;
        this.correctAnswer = correctAnswer;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public double getReward() {
        return reward;
    }

    public void setReward(double reward) {
        this.reward = reward;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }
}
