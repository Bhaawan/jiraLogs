package com.example.jiraLogs.services;

import com.example.jiraLogs.DTO.JiraResponse;
import com.example.jiraLogs.DTO.JiraResponse.WorklogItem;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;


@Service
public class JiraService {

    private RestClient jiraClient;

    public JiraService(RestClient jiraClient) {
        this.jiraClient = jiraClient;
    }

    // This represents the JSON body you send TO Jira
    public record JiraSearchRequest(String jql, String[] fields, int maxResults) {}

    public List<WorklogItem> fetchAllWorkLogs(String startDate, String endDate){
        String jql = "worklogAuthor = currentUser() AND worklogDate >= "+startDate+" AND worklogDate <= "+endDate+" ORDER BY created DESC";

        String jql1 = "worklogAuthor = currentUser() AND worklogDate >= \"2025-11-12\" AND worklogDate <= endOfMonth() ORDER BY created DESC";

        JiraSearchRequest requestBody = new JiraSearchRequest(jql1, new String[]{"worklog"}, 100);

        JiraResponse response = jiraClient.post()
                .uri("/rest/api/3/search/jql")
                .body(requestBody)
                .retrieve()
                .body(JiraResponse.class);

        List<WorklogItem> allMyLogs = new ArrayList<>();

        if(response!=null && response.issues()!=null){
            response.issues().forEach(issue -> {
                // Check for nulls to avoid NullPointerExceptions if data is missing
                if (issue.fields() != null
                        && issue.fields().worklog() != null
                        && issue.fields().worklog().worklogs() != null) {

                    // Add all logs from this issue to our main list
                    allMyLogs.addAll(issue.fields().worklog().worklogs());
                }
            });
        }

        return allMyLogs;
    }
}
