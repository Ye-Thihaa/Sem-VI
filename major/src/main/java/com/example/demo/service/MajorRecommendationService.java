package com.example.demo.service;

import com.example.demo.model.Recommendation;
import com.example.demo.model.RecommendationResponse;
import com.example.demo.model.UserInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class MajorRecommendationService {

    private final RestTemplate restTemplate;
    private static final String FLASK_SERVICE_URL = "http://localhost:5000/predict";

    // Constructor for dependency injection
    public MajorRecommendationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public RecommendationResponse predictMajors(UserInput input) {
        try {
            log.info("Calling Flask ML service at: {}", FLASK_SERVICE_URL);

            // Prepare the request payload to match Flask's expected format
            // Using HashMap because Map.of has argument limits
            Map<String, Object> flaskRequest = new HashMap<>();
            flaskRequest.put("programming", input.getProgramming());
            flaskRequest.put("math", input.getMath());
            flaskRequest.put("ai_ml", input.getAi_ml());
            flaskRequest.put("cloud", input.getCloud());
            flaskRequest.put("business", input.getBusiness());
            flaskRequest.put("networking", input.getNetworking());
            flaskRequest.put("security", input.getSecurity());
            flaskRequest.put("hardware", input.getHardware());
            flaskRequest.put("interest_ai", input.getInterest_ai());
            flaskRequest.put("interest_cloud", input.getInterest_cloud());
            flaskRequest.put("interest_business", input.getInterest_business());
            flaskRequest.put("interest_security", input.getInterest_security());
            flaskRequest.put("interest_low_level", input.getInterest_low_level());
            flaskRequest.put("career_research", input.getCareer_research());
            flaskRequest.put("career_enterprise", input.getCareer_enterprise());
            flaskRequest.put("career_startup", input.getCareer_startup());
            flaskRequest.put("gpa", input.getGpa());
            flaskRequest.put("creativity", input.getCreativity());
            flaskRequest.put("time_management", input.getTime_management());


            // Call Flask service
            // Using a Map to receive the raw JSON response for flexibility
            @SuppressWarnings("unchecked")
            Map<String, Object> rawFlaskResponse = restTemplate.postForObject(
                FLASK_SERVICE_URL,
                flaskRequest,
                Map.class // Receive raw Map first
            );

            if (rawFlaskResponse != null) {
                String status = (String) rawFlaskResponse.get("status");
                if ("success".equals(status)) {
                    log.info("Successfully received predictions from Flask service");

                    RecommendationResponse response = new RecommendationResponse();
                    List<Recommendation> recommendations = new ArrayList<>();

                    // Extract recommendations list from the raw response
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> flaskRecommendations = (List<Map<String, Object>>) rawFlaskResponse.get("recommendations");

                    if (flaskRecommendations != null) {
                        for (Map<String, Object> flaskRecMap : flaskRecommendations) {
                            Recommendation rec = new Recommendation();
                            rec.setMajor((String) flaskRecMap.get("major"));

                            // Flask sends probability as a double, but it might be parsed as Double or Integer
                            Object probObj = flaskRecMap.get("probability");
                            if (probObj instanceof Number) {
                                rec.setProbability(((Number) probObj).doubleValue());
                            } else {
                                // Fallback if parsing fails
                                rec.setProbability(0.0);
                                log.warn("Could not parse probability for major: {}", flaskRecMap.get("major"));
                            }
                            recommendations.add(rec);
                        }
                    }

                    response.setRecommendations(recommendations);
                    response.setStatus("success");
                    return response;
                } else {
                    log.warn("Flask service returned status '{}', message: {}", status, rawFlaskResponse.get("error"));
                }
            } else {
                log.warn("Flask service returned null response");
            }

            // If we get here, the Flask call didn't succeed as expected
            log.info("Falling back to mock recommendations");
            return createMockRecommendations();

        } catch (RestClientException e) {
            log.error("Network error calling Flask service at {}: {}", FLASK_SERVICE_URL, e.getMessage(), e);
        } catch (ClassCastException e) {
            log.error("Data format error from Flask service: {}", e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error in predictMajors: {}", e.getMessage(), e);
        }

        // Fallback to mock data if Flask call fails for any reason
        log.info("Using mock recommendations as final fallback");
        return createMockRecommendations();
    }

    private RecommendationResponse createMockRecommendations() {
        RecommendationResponse response = new RecommendationResponse();
        response.setStatus("test-mode");

        List<Recommendation> recommendations = new ArrayList<>();
        Recommendation rec1 = new Recommendation();
        rec1.setMajor("Computer Science (Mock)");
        rec1.setProbability(85.5);
        recommendations.add(rec1);

        Recommendation rec2 = new Recommendation();
        rec2.setMajor("Data Science (Mock)");
        rec2.setProbability(78.2);
        recommendations.add(rec2);

        Recommendation rec3 = new Recommendation();
        rec3.setMajor("Cybersecurity (Mock)");
        rec3.setProbability(72.8);
        recommendations.add(rec3);

        response.setRecommendations(recommendations);
        return response;
    }
}