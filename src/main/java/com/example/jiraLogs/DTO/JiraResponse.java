package com.example.jiraLogs.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

// Main Wrapper
@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraResponse(List<Issue> issues) {

    // Nested Record: Represents a Single Ticket (Issue)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Issue(String key, Fields fields) {}

    // Nested Record: The "fields" object inside an issue
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Fields(WorklogContainer worklog) {}

    // Nested Record: The wrapper around the list of worklogs
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorklogContainer(List<WorklogItem> worklogs) {}

    // Nested Record: The actual Worklog Data you want
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorklogItem(
            Author author,
            int timeSpentSeconds,
            String started
    ) {}

    // Nested Record: User details
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Author(String accountId, String displayName) {}
}