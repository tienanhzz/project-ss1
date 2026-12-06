
package dto;

public class Collocation {

    private int id;
    private String wordCombination;
    private String meaning;
    private String definition;
    private String exampleSentence;
    private String commonMistake;
    private String topic;

    // Default constructor
    public Collocation() {
    }

    // Constructor for existing code
    public Collocation(String wordCombination,
                       String meaning,
                       String exampleSentence,
                       String commonMistake) {

        this.wordCombination = wordCombination;
        this.meaning = meaning;
        this.exampleSentence = exampleSentence;
        this.commonMistake = commonMistake;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getWordCombination() {
        return wordCombination;
    }

    public void setWordCombination(String wordCombination) {
        this.wordCombination = wordCombination;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getDefinition() {
        return definition;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getExampleSentence() {
        return exampleSentence;
    }

    public void setExampleSentence(String exampleSentence) {
        this.exampleSentence = exampleSentence;
    }

    public String getCommonMistake() {
        return commonMistake;
    }

    public void setCommonMistake(String commonMistake) {
        this.commonMistake = commonMistake;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }
}
