package com.college.tracker.controller;

import com.college.tracker.model.ScoreHistory; // <-- VERIFY THIS LINE IS PRESENT
import com.college.tracker.repository.ScoreHistoryRepository; // <-- VERIFY THIS LINE IS PRESENT
import org.springframework.beans.factory.annotation.Autowired;
import com.college.tracker.repository.ScoreHistoryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class AnalyticsController {

    @Autowired
    private ScoreHistoryRepository scoreHistoryRepository;

    @GetMapping("/api/analytics/progress")
    public Map<String, Object> getStudentProgress(
            @RequestParam("ddNumber") String ddNumber,
            @RequestParam("track") String track) {

        // Uses our custom native query to get 1 clean entry per day
        List<ScoreHistory> historyLogs = scoreHistoryRepository.findDailyProgressLog(ddNumber, track);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM");

        List<String> dates = new ArrayList<>();
        List<Integer> points = new ArrayList<>();

        for (ScoreHistory log : historyLogs) {
            dates.add(log.getRecordedAt().format(dateFormatter));
            points.add(log.getPoints());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("dates", dates);
        response.put("points", points);
        return response;
    }
}