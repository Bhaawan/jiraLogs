package com.example.jiraLogs.services;

import com.example.jiraLogs.DTO.JiraResponse;
import com.example.jiraLogs.DTO.JiraResponse.WorklogItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service
public class JiraService {

    private RestClient jiraClient;

    public JiraService(RestClient jiraClient) {
        this.jiraClient = jiraClient;
    }

    // This represents the JSON body you send TO Jira
    public record JiraSearchRequest(String jql, String[] fields, int maxResults) {}

    public Map<String, ArrayList<LocalDate>> fetchAllWorkLogs(String startDate, String endDate){
        String jql = "worklogAuthor = currentUser() AND worklogDate >= "+startDate+" AND worklogDate <= "+endDate+" ORDER BY created DESC";

        JiraSearchRequest requestBody = new JiraSearchRequest(jql, new String[]{"worklog", "summary"}, 100);

        JiraResponse response = jiraClient.post()
                .uri("/rest/api/3/search/jql")
                .body(requestBody)
                .retrieve()
                .body(JiraResponse.class);

        Map<String,List<WorklogItem>> allMyLogs = new HashMap<>();

        if(response!=null && response.issues()!=null){
            response.issues().forEach(issue -> {
                // Check for nulls to avoid NullPointerExceptions if data is missing

                String issueKey = issue.key();
                JiraResponse.WorklogContainer workLog = fetchWorkLogForIssue(issueKey);

                if(allMyLogs.containsKey(issueKey)){
                    allMyLogs.get(issueKey).addAll(workLog.worklogs());
                }else{
                    allMyLogs.put(issueKey,new ArrayList<>(workLog.worklogs()));
                }
            });
        }

        Map<String, ArrayList<LocalDate>> finalAllMyLogs = new HashMap<>();

        allMyLogs.forEach((issueId, issueLogs)->{
            issueLogs.forEach((log)->{
                if(log.author()!=null && log.author().displayName().equals("Bhaawan Shriwastav")){
                    String logDateTimeStamp = log.started();
                    OffsetDateTime odt = OffsetDateTime.parse(logDateTimeStamp, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
                    LocalDate logDate = odt.toLocalDate();

                    LocalDate start = LocalDate.parse(startDate);
                    LocalDate end = LocalDate.parse(endDate);

                    if(!logDate.isBefore(start) && !logDate.isAfter(end)){
                        if(!(finalAllMyLogs.containsKey(issueId))){
                            finalAllMyLogs.put(issueId, new ArrayList<>());
                        }

                        finalAllMyLogs.get(issueId).add(logDate);
                    }
                }

            });
        });

        return finalAllMyLogs;
    }

    private JiraResponse.WorklogContainer fetchWorkLogForIssue(String key){
        return jiraClient.get()
                .uri("/rest/api/2/issue/"+key+"/worklog")
                .retrieve()
                .body(JiraResponse.WorklogContainer.class);
    }
}
