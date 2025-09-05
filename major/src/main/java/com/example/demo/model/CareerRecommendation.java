// src/main/java/com/example/demo/model/CareerRecommendation.java
package com.example.demo.model;

public class CareerRecommendation {
    private String careerId; // Identifier for the career
    private String careerName; // Human-readable name
    private double score; // Recommendation score

    // Default constructor
    public CareerRecommendation() {}

    // Constructor that matches the usage in CareerRankingService
    // Note: score is 'double', not 'Double'. Primitive 'double' is generally preferred unless nullability is needed.
    public CareerRecommendation(String careerId, String careerName, double score) {
        this.careerId = careerId;
        this.careerName = careerName;
        this.score = score;
    }

    // Getters and setters
    public String getCareerId() { return careerId; }
    public void setCareerId(String careerId) { this.careerId = careerId; }

    public String getCareerName() { return careerName; }
    public void setCareerName(String careerName) { this.careerName = careerName; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}