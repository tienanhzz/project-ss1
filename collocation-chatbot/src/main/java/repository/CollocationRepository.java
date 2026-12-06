
package repository;

import dto.Collocation;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Repository
public class CollocationRepository {

    private final List<Collocation> collocations = new ArrayList<>();

    public CollocationRepository() {
        loadCollocationsFromCSV();
    }

    private void loadCollocationsFromCSV() {

        String filePath = "/data/collocations.csv";

        try (InputStream input = getClass().getResourceAsStream(filePath)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Cannot find file: src/main/resources" + filePath
                );
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8))) {

                String line;
                boolean isHeader = true;

                while ((line = reader.readLine()) != null) {

                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }

                    if (line.isBlank()) {
                        continue;
                    }

                    List<String> fields = parseCSVLine(line);

                    if (fields.size() < 7) {
                        System.err.println("Invalid CSV row: " + line);
                        continue;
                    }

                    Collocation item = new Collocation();

                    item.setId(Integer.parseInt(fields.get(0).trim()));
                    item.setWordCombination(fields.get(1).trim());
                    item.setMeaning(fields.get(2).trim());
                    item.setDefinition(fields.get(3).trim());
                    item.setExampleSentence(fields.get(4).trim());
                    item.setCommonMistake(fields.get(5).trim());
                    item.setTopic(fields.get(6).trim());

                    collocations.add(item);
                }
            }

            System.out.println(
                    "Loaded " + collocations.size() + " collocations from CSV."
            );

        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException(
                    "Failed to load collocations from CSV.", e
            );
        }
    }

    // Read CSV fields, including values containing commas inside quotation marks
    private List<String> parseCSVLine(String line) {

        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    currentField.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (c == ',' && !insideQuotes) {

                fields.add(currentField.toString());
                currentField.setLength(0);

            } else {
                currentField.append(c);
            }
        }

        fields.add(currentField.toString());

        return fields;
    }

    public List<Collocation> findAll() {
        return collocations;
    }

    // Retrieve relevant collocations using keyword matching
    public List<Collocation> findRelevant(String query) {

        if (query == null || query.isBlank()) {
            return new ArrayList<>();
        }

        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        Set<String> queryWords = new HashSet<>(
                Arrays.asList(normalizedQuery.split("[^a-zA-Z]+"))
        );

        List<Collocation> results = new ArrayList<>();

        for (Collocation item : collocations) {

            String combination = safeLower(item.getWordCombination());
            String mistake = safeLower(item.getCommonMistake());
            String meaning = safeLower(item.getMeaning());
            String definition = safeLower(item.getDefinition());
            String example = safeLower(item.getExampleSentence());

            int score = 0;

            if ((!combination.isEmpty() && normalizedQuery.contains(combination))
                    || (!mistake.isEmpty() && normalizedQuery.contains(mistake))) {
                score += 10;
            }

            Set<String> keywords = new HashSet<>();

            keywords.addAll(Arrays.asList(combination.split("[^a-zA-Z]+")));
            keywords.addAll(Arrays.asList(mistake.split("[^a-zA-Z]+")));
            keywords.addAll(Arrays.asList(definition.split("[^a-zA-Z]+")));
            keywords.addAll(Arrays.asList(example.split("[^a-zA-Z]+")));

            for (String word : keywords) {
                if (word.length() > 2 && queryWords.contains(word)) {
                    score++;
                }
            }

            if (score > 0) {
                results.add(item);
            }
        }

        return results;
    }

    public Collocation findByWordCombination(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        String search = keyword.toLowerCase(Locale.ROOT);

        for (Collocation item : collocations) {

            String combination = safeLower(item.getWordCombination());

            if (!combination.isEmpty() && search.contains(combination)) {
                return item;
            }
        }

        return null;
    }

    public Collocation findByCommonMistake(String message) {

        if (message == null || message.isBlank()) {
            return null;
        }

        String search = message.toLowerCase(Locale.ROOT);

        for (Collocation item : collocations) {

            String mistake = safeLower(item.getCommonMistake());

            if (!mistake.isEmpty() && search.contains(mistake)) {
                return item;
            }
        }

        return null;
    }

    private String safeLower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
