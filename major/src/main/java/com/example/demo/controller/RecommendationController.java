// src/main/java/com/example/demo/controller/RecommendationController.java
package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.MajorRecommendationService;
import com.example.demo.service.CareerRankingService;
import com.example.demo.service.CareerProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommend")
@RequiredArgsConstructor
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://127.0.0.1:3000",
        "http://localhost:5173",
        "http://172.20.10.194:5173",
        "https://orbi-uit.vercel.app/ai"
})
@Slf4j
public class RecommendationController {

    private final MajorRecommendationService majorService;
    private final CareerRankingService careerRankingService;
    private final CareerProfileService profileService;

    @PostMapping("/careers")
    public ResponseEntity<CareerRecommendationResponse> getCareerRecommendations(@RequestBody UserInput input) {
        try {
            log.info("Received career recommendation request: {}", input);
            
            // Step 1: Get major predictions
            RecommendationResponse majors = majorService.predictMajors(input);

            // Step 2: Rank careers based on majors and user input
            List<CareerRecommendation> rankedCareers = careerRankingService.rankCareers(input, majors);

            // Step 3: Create response
            CareerRecommendationResponse response = new CareerRecommendationResponse(rankedCareers);
            response.setOriginalMajorRecommendations(majors);

            log.info("Successfully generated {} career recommendations", rankedCareers.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error generating career recommendations", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}