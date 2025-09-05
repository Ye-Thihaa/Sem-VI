package com.example.demo.model;

// Simple DTO for Ollama API response
public class OllamaChatResponse {
    private String model;
    private String response; // This is the generated text
    private boolean done;

    // Getters and Setters
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    @Override
    public String toString() {
        return "OllamaChatResponse{" +
               "model='" + model + '\'' +
               ", response='" + response + '\'' +
               ", done=" + done +
               '}';
    }
}