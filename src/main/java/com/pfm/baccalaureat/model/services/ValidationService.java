package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.model.dao.SQLiteWordDAO;
import com.pfm.baccalaureat.model.dao.WordDAO;
import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.util.Config;

import java.text.Normalizer;

public class ValidationService {

    private final WordDAO wordDAO = new SQLiteWordDAO();
    private final ApiClient apiClient = new ApiClient();

    private ValidationMode getMode() {
        String raw = Config.getOrDefault("validation.mode", "RELAX").toUpperCase();
        try {
            return ValidationMode.valueOf(raw);
        } catch (Exception e) {
            return ValidationMode.RELAX;
        }
    }

    public ValidationOutcome validate(String word, String letter, Category category) {

        if (word == null || word.isBlank()) return new ValidationOutcome(false, false, "Champ vide");
        if (letter == null || letter.isBlank()) return new ValidationOutcome(false, false, "Lettre invalide");
        if (category == null) return new ValidationOutcome(false, false, "Catégorie invalide");

        String w = normalize(word);
        String l = normalize(letter);

        if (!w.startsWith(l)) {
            return new ValidationOutcome(false, false, "Ne commence pas par '" + letter + "'");
        }

        int categoryId = category.getId();
        CategoryType type = CategoryRules.resolve(category);
        ValidationMode mode = getMode();

        // ✅ Cache local
        if (wordDAO.exists(w, l, categoryId)) {
            return new ValidationOutcome(true, true, "OK (cache local)");
        }

        // ✅✅ VÉRIFICATION DE LA CORRESPONDANCE CATÉGORIE <-> TYPE DE MOT
        ValidationOutcome categoryCheck = checkCategoryMatch(word, type);
        if (!categoryCheck.isValid()) {
            return categoryCheck; // retourne l'erreur si pas de correspondance
        }

        // ---------------------------------------------------
        // RELAX: catégories libres validées par règles de base
        // STRICT: tout passe par API
        // ---------------------------------------------------

        boolean isFreeCategory =
                (type == CategoryType.COUNTRY || type == CategoryType.CITY
                        || type == CategoryType.FEMALE_NAME || type == CategoryType.MALE_NAME);

        // ✅ Mode RELAX : pays/ville/prénoms acceptés sans API
        if (mode == ValidationMode.RELAX && isFreeCategory) {
            wordDAO.insert(w, l, categoryId);
            return new ValidationOutcome(true, false, "OK (RELAX: règles de base)");
        }

        // ✅ Sinon -> on valide par API selon catégorie
        boolean ok;

        try {
            if (type == CategoryType.COUNTRY || type == CategoryType.CITY
                    || type == CategoryType.FEMALE_NAME || type == CategoryType.MALE_NAME) {

                ok = apiClient.existsInWikidata(word.trim());
                if (!ok) return new ValidationOutcome(false, false, "Non trouvé sur Wikidata");

                wordDAO.insert(w, l, categoryId);
                return new ValidationOutcome(true, true, "OK (Wikidata)");

            } else {
                // animal/métier/generic -> dictionnaire EN (pour l'instant)
                ok = apiClient.existsInDictionary(w);
                if (!ok) return new ValidationOutcome(false, false, "Mot non trouvé (dictionnaire)");

                wordDAO.insert(w, l, categoryId);
                return new ValidationOutcome(true, true, "OK (dictionnaire)");
            }
        } catch (RuntimeException ex) {
            // ✅ Si API down:
            // - RELAX: on ne casse pas le jeu pour catégories libres
            // - STRICT: 0 points
            if (mode == ValidationMode.RELAX && isFreeCategory) {
                wordDAO.insert(w, l, categoryId);
                return new ValidationOutcome(true, false, "OK (RELAX: API indisponible)");
            }
            return new ValidationOutcome(false, false, "API indisponible");
        }
    }

    /**
     * ✅ NOUVELLE MÉTHODE : Vérifie la cohérence entre le mot et le type de catégorie
     * Retourne une ValidationOutcome avec isValid=false si incohérence détectée
     */
    private ValidationOutcome checkCategoryMatch(String word, CategoryType type) {
        String w = normalize(word);

        switch (type) {
            case COUNTRY:
                // Vérification basique : les pays commencent souvent par majuscule
                // et ne contiennent généralement pas de chiffres
                if (containsDigits(w)) {
                    return new ValidationOutcome(false, false, 
                        "❌ Un pays ne peut pas contenir de chiffres");
                }
                if (w.length() < 3) {
                    return new ValidationOutcome(false, false, 
                        "❌ Le nom d'un pays doit contenir au moins 3 lettres");
                }
                break;

            case CITY:
                // Vérification basique pour les villes
                if (containsDigits(w)) {
                    return new ValidationOutcome(false, false, 
                        "❌ Une ville ne peut pas contenir de chiffres");
                }
                if (w.length() < 2) {
                    return new ValidationOutcome(false, false, 
                        "❌ Le nom d'une ville doit contenir au moins 2 lettres");
                }
                break;

            case FEMALE_NAME:
            case MALE_NAME:
                // Les prénoms ne contiennent pas de chiffres
                if (containsDigits(w)) {
                    return new ValidationOutcome(false, false, 
                        "❌ Un prénom ne peut pas contenir de chiffres");
                }
                if (w.length() < 2) {
                    return new ValidationOutcome(false, false, 
                        "❌ Un prénom doit contenir au moins 2 lettres");
                }
                // Vérification de caractères spéciaux (sauf tiret et apostrophe)
                if (containsInvalidCharactersForName(w)) {
                    return new ValidationOutcome(false, false, 
                        "❌ Un prénom contient uniquement des lettres");
                }
                break;

            case ANIMAL:
                // Les animaux sont des noms communs
                if (containsDigits(w)) {
                    return new ValidationOutcome(false, false, 
                        "❌ Un animal ne peut pas contenir de chiffres");
                }
                if (w.length() < 3) {
                    return new ValidationOutcome(false, false, 
                        "❌ Le nom d'un animal doit contenir au moins 3 lettres");
                }
                break;

            case JOB:
                // Les métiers/professions
                if (containsDigits(w)) {
                    return new ValidationOutcome(false, false, 
                        "❌ Un métier ne peut pas contenir de chiffres");
                }
                if (w.length() < 3) {
                    return new ValidationOutcome(false, false, 
                        "❌ Le nom d'un métier doit contenir au moins 3 lettres");
                }
                break;

            case GENERIC:
                // Pas de vérification spécifique pour les catégories génériques
                if (w.length() < 2) {
                    return new ValidationOutcome(false, false, 
                        "❌ Le mot doit contenir au moins 2 lettres");
                }
                break;
        }

        // Si on arrive ici, la catégorie correspond au type de mot
        return new ValidationOutcome(true, false, "Type correct");
    }

    /**
     * Vérifie si une chaîne contient des chiffres
     */
    private boolean containsDigits(String s) {
        return s != null && s.matches(".*\\d.*");
    }

    /**
     * Vérifie si une chaîne contient des caractères invalides pour un nom/prénom
     * Autorise : lettres, tiret, apostrophe, espace
     */
    private boolean containsInvalidCharactersForName(String s) {
        if (s == null) return true;
        // Autorise uniquement lettres (avec accents), tiret, apostrophe, espace
        return !s.matches("^[a-zA-Z\\u00C0-\\u017F\\s'-]+$");
    }

    private String normalize(String input) {
        String s = input == null ? "" : input.trim();
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase();
    }
}
