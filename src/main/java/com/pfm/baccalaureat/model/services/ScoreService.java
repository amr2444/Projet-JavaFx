package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.util.Config;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ScoreService {

    private static final int DEFAULT_POINTS_VALID = 10;
    private static final int DEFAULT_POINTS_UNIQUE = 20;

    private final ValidationService validationService = new ValidationService();

    public ScoreResult compute(Map<Category, String> inputs, String letter) {

        ScoreResult result = new ScoreResult();

        for (Map.Entry<Category, String> entry : inputs.entrySet()) {
            Category category = entry.getKey();
            String word = entry.getValue();

            if (word == null || word.isBlank()) {
                result.add(category, 0);
                continue;
            }

            ValidationOutcome out;
            try {
                out = validationService.validate(word, letter, category);
            } catch (RuntimeException e) {
                // API HS -> on garde la règle de base: si lettre OK, validé pour catégories libres
                result.add(category, 0);
                continue;
            }

            int points = 0;
            if (out.isValid()) {
                points = getValidPoints();
            }
            result.add(category, points);
        }

        return result;
    }

    public Map<String, ScoreResult> computeMultiplayer(Map<String, Map<Category, String>> inputsByPlayer, String letter) {
        Map<String, Map<Category, ValidationSnapshot>> validatedByPlayer = new LinkedHashMap<>();

        inputsByPlayer.forEach((player, inputs) -> {
            Map<Category, ValidationSnapshot> snapshots = new LinkedHashMap<>();

            for (Map.Entry<Category, String> entry : inputs.entrySet()) {
                Category category = entry.getKey();
                String word = entry.getValue();
                ValidationOutcome outcome;

                if (word == null || word.isBlank()) {
                    outcome = new ValidationOutcome(false, false, "Champ vide");
                } else {
                    try {
                        outcome = validationService.validate(word, letter, category);
                    } catch (RuntimeException e) {
                        outcome = new ValidationOutcome(false, false, "Validation impossible");
                    }
                }

                snapshots.put(category, new ValidationSnapshot(word, outcome));
            }

            validatedByPlayer.put(player, snapshots);
        });

        Map<String, Long> usageCountByCategoryAndWord = validatedByPlayer.values().stream()
                .flatMap(playerSnapshots -> playerSnapshots.entrySet().stream())
                .map(entry -> Map.entry(buildWordKey(entry.getKey(), entry.getValue()), entry.getValue()))
                .filter(entry -> entry.getValue().outcome.isValid() && !entry.getKey().endsWith("|"))
                .collect(Collectors.groupingBy(Map.Entry::getKey, LinkedHashMap::new, Collectors.counting()));

        int validPoints = getValidPoints();
        int uniquePoints = getUniquePoints();

        Map<String, ScoreResult> results = new LinkedHashMap<>();

        validatedByPlayer.forEach((player, snapshots) -> {
            ScoreResult result = new ScoreResult();

            snapshots.forEach((category, snapshot) -> {
                int points = 0;
                if (snapshot.outcome.isValid()) {
                    long usageCount = usageCountByCategoryAndWord.getOrDefault(buildWordKey(category, snapshot), 0L);
                    points = usageCount <= 1 ? uniquePoints : validPoints;
                }
                result.add(category, points);
            });

            results.put(player, result);
        });

        return results;
    }

    private String buildWordKey(Category category, ValidationSnapshot snapshot) {
        return category.getId() + "|" + normalize(snapshot.word);
    }

    private int getConfiguredPoints(String key, int defaultValue) {
        try {
            return Integer.parseInt(Config.getOrDefault(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int getValidPoints() {
        return getConfiguredPoints("score.valid", DEFAULT_POINTS_VALID);
    }

    private int getUniquePoints() {
        return getConfiguredPoints("score.unique", DEFAULT_POINTS_UNIQUE);
    }

    private String normalize(String input) {
        String s = input == null ? "" : input.trim();
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase();
    }

    private static final class ValidationSnapshot {
        private final String word;
        private final ValidationOutcome outcome;

        private ValidationSnapshot(String word, ValidationOutcome outcome) {
            this.word = word == null ? "" : word.trim();
            this.outcome = outcome;
        }
    }
}
