package com.example.demo.service;

import com.example.demo.model.CareerProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct; // Corrected import for Spring Boot 3.x

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class CareerProfileService {

    private List<CareerProfile> careerProfiles;
    private final Map<String, CareerProfile> profileCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void loadCareerProfiles() throws IOException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            ClassPathResource resource = new ClassPathResource("career-profiles.json");
            this.careerProfiles = mapper.readValue(resource.getInputStream(),
                    new TypeReference<List<CareerProfile>>() {});

            // Populate cache for quick lookup
            for (CareerProfile profile : careerProfiles) {
                 // Assuming careerId is set in the JSON or generated
                if (profile.getCareerId() == null || profile.getCareerId().isEmpty()) {
                     // Simple fallback: use career name as ID (ensure uniqueness in JSON)
                     profile.setCareerId(profile.getCareer().toLowerCase().replace(" ", "_"));
                }
                profileCache.put(profile.getCareerId(), profile);
            }
        } catch (IOException e) {
            // Handle the case where the file is missing or invalid
            System.err.println("Warning: Could not load career-profiles.json. Career details will be unavailable. Error: " + e.getMessage());
            this.careerProfiles = List.of(); // Initialize with empty list
        }
    }

    public List<CareerProfile> getAllCareerProfiles() {
        return careerProfiles;
    }

    public CareerProfile findById(String careerId) {
        return profileCache.get(careerId);
    }

    // Simple mock implementation for testing if JSON is missing
    private CareerProfile createMockProfile(String careerId) {
        CareerProfile profile = new CareerProfile();
        profile.setCareerId(careerId);
        profile.setCareer("Mock Career: " + careerId);
        // Add mock data as needed
        return profile;
    }
}