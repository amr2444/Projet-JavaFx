package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.util.Config;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ApiClient {

    private final HttpClient client = HttpClient.newHttpClient();

    /**
     * Dictionnaire (EN) : utile pour ANIMAL / METIER.
     * On lit l'URL depuis config : api.dictionary.url.en
     */
    public boolean existsInDictionary(String word) {
        try {
            String base = getDictionaryUrl();
            String url = base.replace("{word}", urlEncode(word.toLowerCase()));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;

        } catch (Exception e) {
            throw new RuntimeException("API dictionnaire indisponible", e);
        }
    }

    /**
     * Wikidata (FR) : utile pour PAYS / VILLE / NOMS PROPRES.
     * On lit l'URL depuis config : api.wikidata.search
     */
    public boolean existsInWikidata(String query) {
        try {
            String base = Config.get("api.wikidata.search");
            String url = base.replace("{query}", urlEncode(query));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("User-Agent", "BaccalaureatJavaFX/1.0") // recommandé pour Wikidata
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) return false;

            // JSON contient "search":[...] ; si search est vide => pas trouvé
            String body = response.body();
            return body != null && body.contains("\"search\":[") && !body.contains("\"search\":[]");

        } catch (Exception e) {
            throw new RuntimeException("API Wikidata indisponible", e);
        }
    }

    /**
     * Facultatif : si tu veux, tu peux lire validation.language ici
     * mais ce n'est pas obligatoire puisque tu utilises déjà 2 APIs.
     */
    public String getLanguage() {
        return Config.getOrDefault("validation.language", "FR").toUpperCase();
    }

    private String getDictionaryUrl() {
        String language = getLanguage();
        if ("FR".equals(language)) {
            return Config.getOrDefault("api.dictionary.url.fr", Config.get("api.dictionary.url.en"));
        }
        return Config.get("api.dictionary.url.en");
    }

    private String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
