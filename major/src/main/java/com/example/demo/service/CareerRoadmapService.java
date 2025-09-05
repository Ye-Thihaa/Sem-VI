// src/main/java/com/example/demo/service/CareerRoadmapService.java
package com.example.demo.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CareerRoadmapService {

    private Map<String, Object> roadmaps;

    @PostConstruct
    public void loadRoadmaps() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        ClassPathResource resource = new ClassPathResource("roadmaps.json");
        this.roadmaps = mapper.readValue(resource.getInputStream(),
                new TypeReference<Map<String, Object>>() {});
    }

    public Map<String, Object> getRoadmaps() {
        return roadmaps;
    }

    /**
     * Normalize careerId (lowercase, replace underscores with hyphens, trim spaces).
     */
    public String normalize(String careerId) {
        if (careerId == null) return null;
        return careerId.toLowerCase().replace("_", "-").trim();
    }

    /**
     * Get roadmap by normalized career ID.
     */
    public Map<String, Object> getRoadmap(String careerId) {
        if (careerId == null) return null;
        return (Map<String, Object>) roadmaps.get(normalize(careerId));
    }

    /**
     * Find top N careers similar to a given career ID using Levenshtein distance.
     */
    public List<String> findSimilarCareers(String careerId, int topN) {
        if (careerId == null || roadmaps == null) return Collections.emptyList();

        String normalized = normalize(careerId);

        return roadmaps.keySet().stream()
                .sorted(Comparator.comparingInt(c -> levenshteinDistance(normalized, c)))
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * Compute Levenshtein distance between two strings.
     */
    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            for (int j = 0; j <= b.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(
                            Math.min(dp[i - 1][j] + 1,    // deletion
                                    dp[i][j - 1] + 1),   // insertion
                            dp[i - 1][j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1) // substitution
                    );
                }
            }
        }
        return dp[a.length()][b.length()];
    }
}
