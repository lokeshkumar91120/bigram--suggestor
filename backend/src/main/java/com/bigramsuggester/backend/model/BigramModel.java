package com.bigramsuggester.backend.model;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.*;

@Component
public class BigramModel {
    private final Map<String, Map<String, Integer>> bigramMap = new HashMap<>();

    @PostConstruct
    public void loadCorpus() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("corpus.txt")) {
            if (is == null) throw new RuntimeException("corpus.txt not found in resources");

            Scanner scanner = new Scanner(is);
            String prev = null;
            while (scanner.hasNext()) {
                String word = scanner.next().toLowerCase().replaceAll("[^a-z]", "");
                if (prev != null && !word.isEmpty()) {
                    bigramMap
                            .computeIfAbsent(prev, k -> new HashMap<>())
                            .merge(word, 1, Integer::sum);
                }
                prev = word;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load corpus: " + e.getMessage(), e);
        }
    }

    public List<Suggestion> predict(String word, int topN) {
        Map<String, Integer> nextWords = bigramMap.getOrDefault(word.toLowerCase(), Collections.emptyMap());
        int total = nextWords.values().stream().mapToInt(Integer::intValue).sum();

        return nextWords.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(topN)
                .map(e -> new Suggestion(e.getKey(), (double) e.getValue() / total))
                .toList();
    }

    public record Suggestion(String word, double probability) {}
}
