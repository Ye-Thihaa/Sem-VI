// src/main/java/com/example/demo/model/CareerProfile.java
package com.example.demo.model;

import java.util.List;
import java.util.Map;

public class CareerProfile {
    // Add the careerId field
    private String careerId;
    private String career;
    private List<String> relevantMajors;
    private Map<String, Integer> requiredSkills;

    // Default constructor
    public CareerProfile() {}

    // Getter and setter for careerId
    public String getCareerId() {
        return careerId;
    }

    public void setCareerId(String careerId) {
        this.careerId = careerId;
    }

    // Getters and setters for other fields
    public String getCareer() {
        return career;
    }

    public void setCareer(String career) {
        this.career = career;
    }

    public List<String> getRelevantMajors() {
        return relevantMajors;
    }

    public void setRelevantMajors(List<String> relevantMajors) {
        this.relevantMajors = relevantMajors;
    }

    public Map<String, Integer> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(Map<String, Integer> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }
}