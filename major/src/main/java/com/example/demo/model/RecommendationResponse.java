// src/main/java/com/example/demo/model/RecommendationResponse.java
package com.example.demo.model;

import java.util.List;

public class RecommendationResponse {
    private List<Recommendation> recommendations;
    private String status; // Add the status field

    // Default constructor
    public RecommendationResponse() {}

    // Standard Getters and Setters
    public List<Recommendation> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<Recommendation> recommendations) {
        this.recommendations = recommendations;
    }

    // Add the missing getter and setter for status
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}