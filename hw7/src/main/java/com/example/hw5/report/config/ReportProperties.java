package com.example.hw5.report.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.reports")
public class ReportProperties {

    private int maxAttempts = 3;
    private Duration retryDelay = Duration.ofSeconds(5);
    private Duration generationDelay = Duration.ofSeconds(20);
    private Kafka kafka = new Kafka();

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public Duration getRetryDelay() {
        return retryDelay;
    }

    public void setRetryDelay(Duration retryDelay) {
        this.retryDelay = retryDelay;
    }

    public Duration getGenerationDelay() {
        return generationDelay;
    }

    public void setGenerationDelay(Duration generationDelay) {
        this.generationDelay = generationDelay;
    }

    public Kafka getKafka() {
        return kafka;
    }

    public void setKafka(Kafka kafka) {
        this.kafka = kafka;
    }

    public static class Kafka {

        private String eventsTopic = "report-events";
        private String generateTopic = "report-generate-commands";
        private String deleteTopic = "report-delete-commands";

        public String getEventsTopic() {
            return eventsTopic;
        }

        public void setEventsTopic(String eventsTopic) {
            this.eventsTopic = eventsTopic;
        }

        public String getGenerateTopic() {
            return generateTopic;
        }

        public void setGenerateTopic(String generateTopic) {
            this.generateTopic = generateTopic;
        }

        public String getDeleteTopic() {
            return deleteTopic;
        }

        public void setDeleteTopic(String deleteTopic) {
            this.deleteTopic = deleteTopic;
        }
    }
}
