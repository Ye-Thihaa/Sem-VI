// src/main/java/com/example/demo/controller/AiChatController.java
package com.example.demo.controller;

import com.example.demo.model.ApiChatResponse;
import com.example.demo.model.ChatRequest;
import com.example.demo.model.ChatResponse;
import com.example.demo.service.CareerRoadmapService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://127.0.0.1:3000",
        "http://localhost:5173",
        "http://172.20.10.194:5173",
        "https://orbi-uit.vercel.app/ai      "
})
public class AiChatController {

    private static final Logger log = LoggerFactory.getLogger(AiChatController.class);

    private final RestTemplate restTemplate;
    private final CareerRoadmapService careerRoadmapService;
    private static final String OLLAMA_API_URL = "http://localhost:11434/api/generate";
    // --- Updated Default Model ---
    private static final String DEFAULT_OLLAMA_MODEL = "gemma2:2b"; // Changed from phi3:mini

    public AiChatController(RestTemplate restTemplate, CareerRoadmapService careerRoadmapService) {
        this.restTemplate = restTemplate;
        this.careerRoadmapService = careerRoadmapService;
    }

    // ---------------- Mock Endpoints (unchanged) ----------------
    private static final List<String> STATIC_RESPONSES = Arrays.asList(
            "Hello! I'm your AI assistant. I'm currently running in test mode with static responses.",
            "That's an interesting question! Let me think about that for a moment...",
            "I understand what you're asking. Here's my perspective on that topic.",
            "Thanks for sharing that with me. I appreciate you taking the time to explain.",
            "I'm here to help! Is there anything specific you'd like assistance with?",
            "That's a great point. I hadn't considered it from that angle before.",
            "I'm processing your request. Please give me a moment to formulate a response.",
            "Based on what you've told me, here's what I would recommend...",
            "I see what you mean. That's definitely something worth exploring further.",
            "Let me break that down for you in a way that might be easier to understand.",
            "That's a complex topic with several different aspects to consider.",
            "I appreciate your patience as I work through this response.",
            "From my understanding, there are a few key points to address here.",
            "That's an excellent question that deserves a thoughtful answer.",
            "I'm glad you brought that up - it's an important consideration."
    );

    private final AtomicInteger responseIndex = new AtomicInteger(0);
    private final int PORT = 8081;

    private void simulateDelay() {
        try {
            long delay = ThreadLocalRandom.current().nextLong(500, 2001);
            TimeUnit.MILLISECONDS.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "message", "AI Chat Test Server is running",
                "timestamp", Instant.now().toString(),
                "port", PORT
        ));
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("[{}] Received message: \"{}\"", Instant.now(), request.getMessage());
        simulateDelay();

        int currentIndex = responseIndex.getAndIncrement();
        String responseMessage = STATIC_RESPONSES.get(currentIndex % STATIC_RESPONSES.size());

        ChatResponse response = new ChatResponse(
                responseMessage,
                Instant.now().toString(),
                request.getMessage(),
                currentIndex + 1,
                "test-mode"
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/chat")
    public ResponseEntity<ApiChatResponse> alternativeChat(@RequestBody ChatRequest request) {
        log.info("[{}] API Received message: \"{}\"", Instant.now(), request.getMessage());
        simulateDelay();

        int currentIndex = responseIndex.getAndIncrement();
        String responseMessage = STATIC_RESPONSES.get(currentIndex % STATIC_RESPONSES.size());

        ApiChatResponse response = new ApiChatResponse(
                responseMessage,
                Instant.now().toString(),
                request.getMessage(),
                currentIndex + 1
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Attempts to extract a career name from a user's message.
     * Looks for phrases like "tell me more about", "what is a", "explain the role of", etc.
     * This is a simple heuristic and can be improved.
     */
    private Optional<String> extractCareerNameFromMessage(String message) {
        if (message == null || message.isEmpty()) {
            return Optional.empty();
        }

        String lowerMessage = message.toLowerCase().trim();

        // Define patterns to capture the career name after certain phrases
        // The capturing group `(.+)` tries to get the rest of the message after the phrase.
        // Added pattern for "what is XYZ?" like "what is HPC?"
        List<Pattern> patterns = Arrays.asList(
            Pattern.compile("tell me more about\\s+(.+)"),
            Pattern.compile("tell me about\\s+(.+)"),
            Pattern.compile("what is\\s+(?:a|an)\\s+(.+)"),
            Pattern.compile("what is the\\s+(.+)\\s+career"),
            Pattern.compile("explain\\s+(?:the\\s+)?(?:role|career)\\s+(?:of|in)\\s+(.+)"),
            Pattern.compile("i want to know about\\s+(.+)"),
            Pattern.compile("can you tell me about\\s+(.+)"),
            Pattern.compile("details?\\s+(?:on|about)\\s+(.+)"),
            Pattern.compile("roadmap\\s+(?:for|of)\\s+(.+)"),
            // --- Added Pattern ---
            // Match "what is XYZ?" where XYZ is 1-4 words, allowing for a question mark
            Pattern.compile("what is\\s+([a-z]+(?:\\s+[a-z]+){0,3})\\??"),
            // --- End Added Pattern ---
            // Catch-all: if the message is just a few words, maybe it's the career name?
            // This is risky, so we'll make it very specific (1-4 words, no punctuation)
            Pattern.compile("^([a-z]+(?:\\s+[a-z]+){0,3})$")
        );

        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(lowerMessage);
            if (matcher.find()) {
                // Group 1 is the captured career name phrase
                String potentialCareerName = matcher.group(1).trim();
                // Basic filter: ignore very short or very long guesses, or those with numbers
                if (potentialCareerName.length() >= 2 && potentialCareerName.length() <= 30 &&
                    !potentialCareerName.matches(".*\\d.*") && !potentialCareerName.equals("career")) {
                    // Normalize the extracted name for matching (e.g., "full stack developer" -> "full-stack-developer")
                    String normalized = potentialCareerName.toLowerCase().replace(" ", "-").replace("_", "-");
                    log.debug("Extracted potential career name from message '{}': '{}'", message, normalized);
                    return Optional.of(normalized);
                }
            }
        }

        log.debug("No career name could be extracted from message: '{}'", message);
        return Optional.empty();
    }

    /**
     * Finds the best matching career ID from the loaded roadmaps based on a potentially partial or misspelled name.
     * First tries for an exact match (after normalization).
     * If not found, uses the existing findSimilarCareers logic to find the closest match.
     */
    private Optional<String> findBestMatchingCareerId(String potentialCareerName) {
        if (potentialCareerName == null || potentialCareerName.isEmpty()) {
            return Optional.empty();
        }

        Set<String> availableIds = careerRoadmapService.getRoadmaps().keySet();
        if (availableIds.isEmpty()) {
            return Optional.empty();
        }

        // 1. Try exact normalized match
        String normalizedInput = careerRoadmapService.normalize(potentialCareerName); // Use existing normalization
        if (availableIds.contains(normalizedInput)) {
            log.debug("Found exact match for career name '{}': '{}'", potentialCareerName, normalizedInput);
            return Optional.of(normalizedInput);
        }

        // 2. If no exact match, find the single most similar career ID
        // findSimilarCareers returns a list, we take the first (most similar)
        List<String> similarCareers = careerRoadmapService.findSimilarCareers(normalizedInput, 1);
        if (!similarCareers.isEmpty()) {
            String bestMatch = similarCareers.get(0);
            log.debug("Found similar career for '{}' -> '{}'", potentialCareerName, bestMatch);
            return Optional.of(bestMatch);
        }

        log.debug("No matching career ID found for '{}'", potentialCareerName);
        return Optional.empty();
    }

    // ---------------- Ollama RAG Endpoint (updated to answer without strict career context and improved prompts) ----------------
    @PostMapping("/ollama/chat")
    public ResponseEntity<Map<String, Object>> chatWithOllama(@RequestBody Map<String, Object> payload) {
        try {
            String userMessage = (String) payload.getOrDefault("message", "").toString().trim();
            String modelName = (String) payload.getOrDefault("model", DEFAULT_OLLAMA_MODEL); // Use updated default
            String requestedCareer = (String) payload.get("career"); // Can be null

            if (userMessage.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Message cannot be empty.",
                        "status", "error"
                ));
            }

            String effectiveCareerId = null; // The career ID we will actually use
            Object roadmapData = null; // The roadmap data, if found

            // --- Determine the effective career context and load data ---
            if (requestedCareer != null && !requestedCareer.trim().isEmpty()) {
                // 1. If career ID was explicitly provided (e.g., from button click), use it.
                effectiveCareerId = requestedCareer.toLowerCase().replace("_", "-");
                log.debug("Using explicitly provided career ID: {}", effectiveCareerId);
                roadmapData = careerRoadmapService.getRoadmap(effectiveCareerId);
                if (roadmapData == null) {
                     log.info("Roadmap data not found for explicitly provided career ID: {}", effectiveCareerId);
                     // We have an ID but no data. We'll proceed with roadmapData = null.
                     // The prompt will handle this case.
                }
            } else {
                // 2. If no career ID provided, try to infer it from the message.
                log.debug("No career ID provided, attempting to extract from message: {}", userMessage);
                Optional<String> extractedCareerName = extractCareerNameFromMessage(userMessage);
                if (extractedCareerName.isPresent()) {
                    Optional<String> matchedCareerId = findBestMatchingCareerId(extractedCareerName.get());
                    if (matchedCareerId.isPresent()) {
                        effectiveCareerId = matchedCareerId.get();
                        log.info("Inferred career ID '{}' from message: {}", effectiveCareerId, userMessage);
                        roadmapData = careerRoadmapService.getRoadmap(effectiveCareerId);
                         if (roadmapData == null) {
                             log.warn("Roadmap data not found for inferred career ID: {}", effectiveCareerId);
                             // Proceed with roadmapData = null
                         }
                    } else {
                        log.info("Could not find a matching career ID for the name extracted from the message: {}", userMessage);
                        // effectiveCareerId and roadmapData remain null
                    }
                } else {
                     log.debug("Could not extract a potential career name from the message.");
                     // effectiveCareerId and roadmapData remain null
                }
            }

            // --- Construct the Prompt based on available context ---
            String fullPrompt;
            if (roadmapData != null && effectiveCareerId != null) {
                // --- CASE: Roadmap data IS available ---
                log.debug("Generating prompt with roadmap data for career ID: {}", effectiveCareerId);
                // --- Updated Prompt Wording ---
                String context = "You are a specialized career advisor AI with detailed knowledge of the career path: " + effectiveCareerId + ".\n"
                        + "First, attempt to answer the user's question using ONLY the detailed information about this career path provided below.\n"
                        + "If the question cannot be fully answered using the provided career information:\n"
                        + "1.  State clearly that the specific details are not found within the provided career information.\n"
                        + "2.  Then, offer a helpful general response based on your broader knowledge if you believe it's relevant and useful.\n"
                        + "3.  Clearly indicate which part of your response comes from the specific career information versus your general knowledge (e.g., 'Based on the information for " + effectiveCareerId + ": ...', 'However, drawing from general knowledge: ...').\n"
                        + "4.  Avoid simply saying 'I don't know'. Be informative and guide the user.\n"
                        + "--- Detailed Information for Career: " + effectiveCareerId + " ---\n"
                        + new ObjectMapper().writeValueAsString(roadmapData) + "\n"
                        + "--- End of Career Information ---\n\n";
                // --- End Updated Prompt Wording ---

                fullPrompt = context + "User Question: " + userMessage + "\nProvide your response following the instructions above:";

            } else {
                // --- CASE: Roadmap data is NOT available (either ID not found or ID not provided/inferred) ---
                log.debug("Generating prompt WITHOUT specific roadmap data.");
                // --- Updated General Prompt Wording ---
                String generalContext = "You are a helpful and knowledgeable career advisor AI, with broad knowledge specializing in Information Technology (IT) careers.\n"
                        + "The user has asked a question that does not seem to be about a specific, predefined career path, or the specific career path information is not available.\n"
                        + "Please provide a helpful and informative answer drawing from your general knowledge about IT careers, skills, education, and industry trends.\n"
                        + "Be conversational, friendly, and aim to guide the user. If the question is unrelated to careers or IT, politely acknowledge that and try to steer the conversation back if possible, or provide a very brief, general answer.\n"
                        + "Avoid saying 'I don't know' if you can provide any relevant information.\n\n";
                // --- End Updated General Prompt Wording ---

                fullPrompt = generalContext + "User Question: " + userMessage + "\nProvide your response as a helpful IT career advisor:";

            }

            // --- Call Ollama with the constructed prompt ---
            Map<String, Object> ollamaRequestBody = Map.of(
                    "model", modelName,
                    "prompt", fullPrompt,
                    "stream", false
            );
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(ollamaRequestBody, new HttpHeaders() {{
                setContentType(MediaType.APPLICATION_JSON);
            }});

            Map<String, Object> ollamaResponse = restTemplate.postForObject(OLLAMA_API_URL, entity, Map.class);

            if (ollamaResponse != null && ollamaResponse.containsKey("response")) {
                Map<String, Object> successResponse = new HashMap<>();
                successResponse.put("reply", ((String) ollamaResponse.get("response")).trim());
                successResponse.put("status", "success");
                // Optionally add context info to the response
                if (effectiveCareerId != null) {
                    successResponse.put("context_career_id", effectiveCareerId);
                }
                // Indicate if the response was based on a specific roadmap or was general knowledge
                successResponse.put("context_type", roadmapData != null ? "career_roadmap" : "general_knowledge");

                return ResponseEntity.ok(successResponse);
            } else {
                return ResponseEntity.status(500).body(Map.of(
                        "error", "Unexpected response from Ollama.",
                        "status", "error"
                ));
            }


        } catch (Exception e) {
            log.error("Error processing Ollama chat request: ", e);
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to get response from Ollama: " + e.getMessage(),
                    "status", "error"
            ));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "server", "AI Chat Test Server (Java/Spring Boot)",
                "version", "1.0.0",
                "status", "running",
                "port", PORT,
                "endpoints", List.of("/health", "/chat", "/api/chat", "/status", "/ollama/chat"),
                "totalResponses", responseIndex.get(),
                "availableResponses", STATIC_RESPONSES.size(),
                "timestamp", Instant.now().toString()
        ));
    }
}