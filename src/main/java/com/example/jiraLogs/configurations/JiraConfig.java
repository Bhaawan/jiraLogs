package com.example.jiraLogs.configurations;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.Base64;

@Configuration
public class JiraConfig {
    @Value("${jira.url}")
    private String jiraUrl;

    @Value("${jira.username}")
    private String jiraUserName;

    @Value("${jira.token}")
    private String jiraToken;

    @Bean
    public RestClient jiraClient() {
        // 1. Prepare the "Basic Auth" string (User:Token)
        String auth = jiraUserName + ":" + jiraToken;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

        // 2. Build the client with the Header attached permanently
        return RestClient.builder()
                .baseUrl(jiraUrl)
                .defaultHeader("Authorization", "Basic " + encodedAuth)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
