package com.example.jiraLogs.Controllers;

import com.example.jiraLogs.DTO.JiraResponse;
import com.example.jiraLogs.services.JiraService;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.jiraLogs.DTO.JiraResponse;
import com.example.jiraLogs.DTO.JiraResponse.WorklogItem;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/apiV1/")
public class JiraController {

    private final JiraService jiraService;

    public JiraController(JiraService jiraService){
        this.jiraService=jiraService;
    }

    @GetMapping("/getlogs")
    public ResponseEntity<Map<String, ArrayList<LocalDate>>> getLogs(){
        return new ResponseEntity<Map<String, ArrayList<LocalDate>>>(jiraService.fetchAllWorkLogs("2025-11-01", "2025-11-30"), HttpStatus.OK);
    }
}
