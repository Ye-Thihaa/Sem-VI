// src/main/java/com/example/demo/service/CareerRankingService.java

package com.example.demo.service;

import com.example.demo.model.CareerProfile; // Import CareerProfile
import com.example.demo.model.CareerRecommendation;
import com.example.demo.model.Recommendation;
import com.example.demo.model.RecommendationResponse;
import com.example.demo.model.UserInput;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CareerRankingService {

    // Inject CareerProfileService to access loaded profiles
    private final CareerProfileService careerProfileService;

    // The map linking majors to potential careers
    // This will now be populated dynamically or based on career-profiles.json IDs
    private final Map<String, List<CareerScoreMapping>> MAJOR_TO_CAREERS = new HashMap<>();

    // Constructor for dependency injection
    public CareerRankingService(CareerProfileService careerProfileService) {
        this.careerProfileService = careerProfileService;
        // Initialize MAJOR_TO_CAREERS using IDs from career-profiles.json
        initializeMajorToCareers();
    }

    /**
     * Initializes the MAJOR_TO_CAREERS map using career IDs from career-profiles.json.
     * This replaces the hardcoded static initialization.
     * You need to define which majors map to which career IDs.
     * Example logic shown - you'll need to adjust based on your actual profile data or add metadata to profiles.
     */
    private void initializeMajorToCareers() {
        // Get all loaded career profiles
        List<CareerProfile> profiles = careerProfileService.getAllCareerProfiles();

        // Example: Manually map majors to career IDs based on your knowledge or profile metadata
        // You might need to add a 'relatedMajors' field or similar to your CareerProfile model
        // For now, assuming some logic or predefined mapping

        // --- Example Mappings (YOU NEED TO CUSTOMIZE THIS LOGIC) ---
        // This part is crucial and depends on how you determine relevance.
        // Option 1: Hardcode based on your knowledge of the profiles
        // Option 2: Add metadata to career-profiles.json (e.g., "relatedMajors": ["Computer Science", "SE"])
        // Option 3: Use keywords/tags from profiles to match with major names (requires parsing/profile updates)

        // Example hardcoded mapping (replace with your actual logic/IDs from profiles):
        // Make sure the IDs like "full-stack-developer", "data-scientist" match exactly with careerId in career-profiles.json
        // --- Updated Major to Career Mappings based on 7 Majors and roadmaps.json IDs ---

        // 1. SE: Software Engineering
        MAJOR_TO_CAREERS.put("SE", Arrays.asList(
            new CareerScoreMapping("full-stack-developer", 0.95),
            new CareerScoreMapping("backend-developer", 0.90),
            new CareerScoreMapping("api-developer", 0.90),
            new CareerScoreMapping("web-developer", 0.85),
            new CareerScoreMapping("mobile-developer", 0.80),
            new CareerScoreMapping("devops-engineer", 0.90),
            new CareerScoreMapping("cloud-engineer", 0.85),
            new CareerScoreMapping("solution-architect", 0.80), // Note: snippet has 'solution-architect'
            new CareerScoreMapping("qa-engineer", 0.75),
            new CareerScoreMapping("scrum-master", 0.70),
            new CareerScoreMapping("site-reliability-engineer", 0.80) // From snippet
            // Add more IDs from roadmaps.json relevant to SE
        ));

        // 2. KE: Knowledge Engineering (Aligned with AI/ML/Data Science)
        MAJOR_TO_CAREERS.put("KE", Arrays.asList(
            // Using specific AI/ML roles from snippet as 'ai-ml-engineer' is not directly present
            new CareerScoreMapping("nlp-engineer", 0.90), // High relevance
            new CareerScoreMapping("computer-vision-engineer", 0.90), // High relevance
            new CareerScoreMapping("data-scientist", 0.85), // Common term, might need verification in full file
            new CareerScoreMapping("data-analyst", 0.80),
            new CareerScoreMapping("data-engineer", 0.80)
            // Add more IDs from roadmaps.json relevant to KE/AI/ML if present
        ));

        // 3. BIS: Business Information Systems
        MAJOR_TO_CAREERS.put("BIS", Arrays.asList(
            new CareerScoreMapping("business-analyst", 0.95),
            new CareerScoreMapping("project-manager", 0.90),
            // IDs like 'product-manager', 'erp-consultant', 'business-intelligence-analyst'
            // are not in the snippet. Using closest available.
            new CareerScoreMapping("data-analyst", 0.80) // Overlap with data analysis
            // Add more IDs relevant to BIS if present in full roadmaps.json
        ));

        // 4. HPC: High-Performance Computing
        MAJOR_TO_CAREERS.put("HPC", Arrays.asList(
            new CareerScoreMapping("systems-engineer", 0.90),
            new CareerScoreMapping("embedded-systems-engineer", 0.85),
            new CareerScoreMapping("performance-engineer", 0.80)
            // 'hpc-engineer' not in snippet. Using related roles.
            // Add more IDs relevant to HPC if present in full roadmaps.json
        ));

        // 5. CN: Computer Networks
        MAJOR_TO_CAREERS.put("CN", Arrays.asList(
            // 'network-engineer', 'systems-administrator' not in snippet.
            // Using overlapping security and cloud roles which often involve networking.
            new CareerScoreMapping("security-analyst", 0.85), // Overlap with Cybersecurity
            new CareerScoreMapping("penetration-tester", 0.80), // Overlap
            new CareerScoreMapping("cloud-engineer", 0.85), // Networking in cloud is relevant
            new CareerScoreMapping("devops-engineer", 0.75), // Overlap
            new CareerScoreMapping("cloud-security-engineer", 0.80) // From snippet
            // Add more IDs relevant to CN if present in full roadmaps.json
        ));

        // 6. ES: Embedded Systems
        MAJOR_TO_CAREERS.put("ES", Arrays.asList(
            new CareerScoreMapping("embedded-systems-engineer", 0.95),
            new CareerScoreMapping("firmware-engineer", 0.90),
            // 'hardware-engineer', 'iot-engineer' not in snippet.
            new CareerScoreMapping("systems-engineer", 0.80) // Overlap
            // Add more IDs relevant to ES if present in full roadmaps.json
        ));

        // 7. Cyber Security
        MAJOR_TO_CAREERS.put("Cyber Security", Arrays.asList(
            new CareerScoreMapping("security-analyst", 0.95), // Updated ID from snippet
            new CareerScoreMapping("penetration-tester", 0.90),
            // 'information-security-analyst' not directly in snippet, using 'security-analyst'.
            // 'ethical-hacker', 'security-engineer', 'security-architect' not in snippet.
            new CareerScoreMapping("cloud-security-engineer", 0.85) // From snippet
            // Add more IDs relevant to Cyber Security if present in full roadmaps.json
        ));

        // Default fallback mapping (keep this part or adjust if needed)
        List<String> defaultCareerIds = profiles.stream()
                                            .map(CareerProfile::getCareerId) // Remove limit to get all
                                            .filter(Objects::nonNull)
                                            .collect(Collectors.toList());

        // Limit default mappings to a reasonable number, e.g., 10
        List<CareerScoreMapping> defaultMappings = defaultCareerIds.stream()
                                                                .limit(10) // Limit fallbacks
                                                                .map(id -> new CareerScoreMapping(id, 0.5))
                                                                .collect(Collectors.toList());

        MAJOR_TO_CAREERS.put("default", defaultMappings);
        // --- End Updated Mappings ---
    }


    /**
     * Ranks careers based on the predicted majors and user's specific interests/skills.
     *
     * @param input The UserInput containing specific interests and skills.
     * @param majors The RecommendationResponse from the Flask ML model.
     * @return A list of ranked CareerRecommendation objects.
     */
    public List<CareerRecommendation> rankCareers(UserInput input, RecommendationResponse majors) {
        Map<String, Double> careerScores = new HashMap<>();

        // 1. Score based on predicted majors and the knowledge base
        if (majors != null && majors.getRecommendations() != null) {
            for (Recommendation majorRec : majors.getRecommendations()) {
                String major = majorRec.getMajor();
                double probability = majorRec.getProbability() / 100.0; // Convert percentage to 0-1 scale

                // Use the dynamically initialized MAJOR_TO_CAREERS map
                List<CareerScoreMapping> potentialCareers = MAJOR_TO_CAREERS.getOrDefault(major, MAJOR_TO_CAREERS.get("default"));
                for (CareerScoreMapping mapping : potentialCareers) {
                    String careerId = mapping.getCareerId();
                    double majorScoreFactor = mapping.getScoreFactor();
                    // Calculate score contribution from this major
                    double scoreContribution = probability * majorScoreFactor * 100; // Scale back up
                    // Accumulate scores for each career
                    careerScores.merge(careerId, scoreContribution, Double::sum);
                }
            }
        }

        // 2. Boost scores based on direct user interests (using IDs from career-profiles.json)
        boostScoresForInterests(input, careerScores);

        // 3. Convert map to list and sort
        List<CareerRecommendation> rankedCareers = careerScores.entrySet().stream()
                .map(entry -> {
                    // Try to get the display name from CareerProfileService
                    CareerProfile profile = careerProfileService.findById(entry.getKey());
                    String displayName = (profile != null) ? profile.getCareer() : entry.getKey().replace("-", " ").replace("_", " ");
                    return new CareerRecommendation(entry.getKey(), displayName, entry.getValue());
                })
                .sorted((c1, c2) -> Double.compare(c2.getScore(), c1.getScore())) // Descending order
                .limit(5) // Top 5 careers
                .collect(Collectors.toList());

        // Handle case where no scores were calculated (e.g., all unknown majors)
        // Use career IDs from career-profiles.json for fallback
        if (rankedCareers.isEmpty()) {
             List<CareerProfile> profiles = careerProfileService.getAllCareerProfiles();
             // Add a few default careers from the loaded profiles as fallback
             int count = 0;
             for(CareerProfile profile : profiles) {
                 if (profile.getCareerId() != null && count < 3) { // Add top 3 as fallback example
                     // Use display name from profile if available
                     String displayName = profile.getCareer() != null ? profile.getCareer() : profile.getCareerId().replace("-", " ").replace("_", " ");
                     rankedCareers.add(new CareerRecommendation(profile.getCareerId(), displayName, 75.0)); // Assign default score
                     count++;
                 }
             }
             // Re-sort if defaults were added
             rankedCareers.sort((c1, c2) -> Double.compare(c2.getScore(), c1.getScore()));
             rankedCareers = rankedCareers.stream().limit(5).collect(Collectors.toList());
        }

        return rankedCareers;
    }

    /**
     * Boosts career scores based on direct user interests and skills.
     * This method uses career IDs that are confirmed to exist in the roadmaps.txt snippet
     * and are also used in the MAJOR_TO_CAREERS mapping to ensure consistency.
     * Ensure these IDs match those available in career-profiles.json.
     */
    private void boostScoresForInterests(UserInput input, Map<String, Double> careerScores) {
        // --- Boosts based on specific interests (0-10 scale) ---

        // Boost for AI/ML interest
        // Using specific roles from the roadmaps.txt snippet
        if (input.getInterest_ai() > 7) {
            careerScores.merge("nlp-engineer", input.getInterest_ai() * 2.0, Double::sum);
            careerScores.merge("computer-vision-engineer", input.getInterest_ai() * 1.9, Double::sum);
            // If 'data-scientist' is confirmed in your full roadmaps.json and career-profiles.json, include it:
            // careerScores.merge("data-scientist", input.getInterest_ai() * 1.8, Double::sum);
            careerScores.merge("data-analyst", input.getInterest_ai() * 1.7, Double::sum); // Overlap
        }

        // Boost for Cloud interest
        if (input.getInterest_cloud() > 7) {
            careerScores.merge("cloud-engineer", input.getInterest_cloud() * 2.0, Double::sum);
            careerScores.merge("devops-engineer", input.getInterest_cloud() * 1.8, Double::sum);
            careerScores.merge("site-reliability-engineer", input.getInterest_cloud() * 1.7, Double::sum);
            careerScores.merge("cloud-architect", input.getInterest_cloud() * 1.6, Double::sum);
            careerScores.merge("cloud-security-engineer", input.getInterest_cloud() * 1.5, Double::sum);
        }

        // Boost for Cybersecurity interest
        // Using 'security-analyst' as the primary ID based on the snippet
        if (input.getInterest_security() > 7) {
            careerScores.merge("security-analyst", input.getInterest_security() * 2.0, Double::sum);
            careerScores.merge("penetration-tester", input.getInterest_security() * 1.8, Double::sum);
            // If 'information-security-analyst' is confirmed in your full files, include it:
            // careerScores.merge("information-security-analyst", input.getInterest_security() * 1.7, Double::sum);
            careerScores.merge("cloud-security-engineer", input.getInterest_security() * 1.6, Double::sum);
        }

        // Boost for Low-level/Embedded Systems interest
        if (input.getInterest_low_level() > 7) {
            careerScores.merge("embedded-systems-engineer", input.getInterest_low_level() * 2.0, Double::sum);
            careerScores.merge("firmware-engineer", input.getInterest_low_level() * 1.8, Double::sum);
            careerScores.merge("systems-engineer", input.getInterest_low_level() * 1.7, Double::sum);
        }

        // Boost for Business/Enterprise interest
        if (input.getInterest_business() > 7) {
            careerScores.merge("business-analyst", input.getInterest_business() * 2.0, Double::sum);
            // If 'product-manager' is confirmed, include it:
            // careerScores.merge("product-manager", input.getInterest_business() * 1.8, Double::sum);
            careerScores.merge("project-manager", input.getInterest_business() * 1.7, Double::sum);
        }

        // --- Boosts based on specific skill levels (0-10 scale) ---

        // Boost based on AI/ML skill level (using specific roles from snippet)
        if (input.getAi_ml() > 8) {
            careerScores.merge("nlp-engineer", input.getAi_ml() * 1.5, Double::sum);
            careerScores.merge("computer-vision-engineer", input.getAi_ml() * 1.4, Double::sum);
            // If 'data-scientist' is confirmed, include it:
            // careerScores.merge("data-scientist", input.getAi_ml() * 1.3, Double::sum);
        }

        // Boost based on Cloud skill level
        if (input.getCloud() > 8) {
            careerScores.merge("cloud-engineer", input.getCloud() * 1.5, Double::sum);
            careerScores.merge("devops-engineer", input.getCloud() * 1.4, Double::sum);
            careerScores.merge("site-reliability-engineer", input.getCloud() * 1.3, Double::sum);
        }

        // Boost based on Security skill level (using 'security-analyst')
        if (input.getSecurity() > 8) {
            careerScores.merge("security-analyst", input.getSecurity() * 1.5, Double::sum);
            careerScores.merge("penetration-tester", input.getSecurity() * 1.4, Double::sum);
            // If 'information-security-analyst' is confirmed, include it:
            // careerScores.merge("information-security-analyst", input.getSecurity() * 1.3, Double::sum);
        }

        // --- Boosts based on specific preferences (0-10 scale) ---

        if (input.getCareer_research() > 7) {
            // Boost roles associated with research/advanced technical work
            careerScores.merge("nlp-engineer", input.getCareer_research() * 1.6, Double::sum);
            careerScores.merge("computer-vision-engineer", input.getCareer_research() * 1.6, Double::sum);
            // If 'data-scientist' or 'research-scientist' is confirmed, include them:
            // careerScores.merge("data-scientist", input.getCareer_research() * 1.5, Double::sum);
            // careerScores.merge("research-scientist", input.getCareer_research() * 1.5, Double::sum);
        }

        if (input.getCareer_enterprise() > 7) {
            // Boost roles suitable for large organizations
            // Using 'solution-architect' from the snippet
            careerScores.merge("solution-architect", input.getCareer_enterprise() * 1.8, Double::sum);
            careerScores.merge("project-manager", input.getCareer_enterprise() * 1.6, Double::sum);
            // If 'enterprise-architect' is confirmed, include it:
            // careerScores.merge("enterprise-architect", input.getCareer_enterprise() * 1.7, Double::sum);
        }

        if (input.getCareer_startup() > 7) {
            // Boost roles suitable for startups (often generalist/full-stack)
            careerScores.merge("full-stack-developer", input.getCareer_startup() * 1.7, Double::sum);
            // If 'product-manager' is confirmed, include it:
            // careerScores.merge("product-manager", input.getCareer_startup() * 1.6, Double::sum);
        }

        // Note on other UserInput fields:
        // - Programming, Math, Business, Networking, Hardware:
        //   These are primarily factored into the major-based scoring via MAJOR_TO_CAREERS
        //   and the relevance checks in the major-specific ranking logic (if using the advanced version).
        //   They can also be used here for specific boosts if desired, e.g.:
        //   if (input.getNetworking() > 8) {
        //       careerScores.merge("security-analyst", input.getNetworking() * 1.2, Double::sum); // Overlap
        //   }
        //
        // - GPA: Handled as a global multiplier in the main ranking logic.
        // - Time Management, Creativity: Softer skills, harder to tie directly to specific careers here.
        //   They could potentially provide minor boosts if specific roles value them highly
        //   and you have a way to identify those roles.
    }

    // Helper class (keep this as is)
    private static class CareerScoreMapping {
        private final String careerId;
        private final double scoreFactor;

        public CareerScoreMapping(String careerId, double scoreFactor) {
            this.careerId = careerId;
            this.scoreFactor = scoreFactor;
        }

        public String getCareerId() {
            return careerId;
        }

        public double getScoreFactor() {
            return scoreFactor;
        }
    }
}