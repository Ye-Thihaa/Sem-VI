// src/main/java/com/example/demo/model/CareerRecommendationResponse.java
package com.example.demo.model;

import java.util.List;

public class CareerRecommendationResponse {
    private List<CareerRecommendation> rankedCareers;
    private RecommendationResponse originalMajorRecommendations;

    // Add default constructor
    public CareerRecommendationResponse() {}

    public CareerRecommendationResponse(List<CareerRecommendation> rankedCareers) {
        this.rankedCareers = rankedCareers;
    }

    // Getters and setters
    public List<CareerRecommendation> getRankedCareers() { return rankedCareers; }
    public void setRankedCareers(List<CareerRecommendation> rankedCareers) { this.rankedCareers = rankedCareers; }

    public RecommendationResponse getOriginalMajorRecommendations() { return originalMajorRecommendations; }
    public void setOriginalMajorRecommendations(RecommendationResponse originalMajorRecommendations) {
        this.originalMajorRecommendations = originalMajorRecommendations;
    }
}